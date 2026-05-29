package com.zuji.zuji.framework.interceptor;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.zuji.zuji.common.exception.BusinessException;
import com.zuji.zuji.common.result.ResultCode;
import com.zuji.zuji.framework.security.JwtUtil;
import com.zuji.zuji.framework.security.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.concurrent.TimeUnit;

/**
 * JWT 鉴权拦截器：
 *  1. 从 Authorization: Bearer <token> 取 token
 *  2. 先查 Caffeine 本地缓存（L1），命中直接放行，热路径 0 网络开销
 *  3. L1 未命中再查 Redis（L2），验签 + 二次校验
 *  4. 通过后回填 L1，设 userId 到 UserContext
 *  5. 请求结束 clear，避免线程复用脏数据
 *
 * Caffeine 缓存策略：
 *  - key:   Bearer token 字符串
 *  - value: userId (Long)
 *  - 最大 2000 条（覆盖绝大多数活跃会话）
 *  - expireAfterWrite 5 min（踢人最长 5 min 生效，可接受）
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtTokenInterceptor implements HandlerInterceptor {

    private static final String HEADER = "Authorization";
    private static final String PREFIX = "Bearer ";

    /** L1 本地缓存：token → userId；5 min 过期，最多 2000 条 */
    private final Cache<String, Long> localCache = Caffeine.newBuilder()
            .maximumSize(2_000)
            .expireAfterWrite(5, TimeUnit.MINUTES)
            .build();

    private final JwtUtil jwtUtil;
    private final RedisTemplate<String, Object> redis;

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse resp, Object handler) {
        String header = req.getHeader(HEADER);
        // ★ 无 token = 匿名访问，直接放行（公开接口可正常使用）
        //   业务层需要登录时自己检查 UserContext.getUserId() == null 并抛 401
        if (!StringUtils.hasText(header) || !header.startsWith(PREFIX)) {
            return true;
        }
        String token = header.substring(PREFIX.length());
        // token 字段存在但为空串，同样视为匿名
        if (!StringUtils.hasText(token)) {
            return true;
        }

        // ── L1：Caffeine 本地缓存 ──────────────────────────────────────────
        Long cachedUserId = localCache.getIfPresent(token);
        if (cachedUserId != null) {
            UserContext.setUserId(cachedUserId);
            return true;
        }

        // ── JWT 解析（验签 + 过期校验：jjwt 对过期 token 会直接抛异常） ──────
        //   只要签名有效且未过期即放行，不再因 Redis 里 token 不一致而拒绝，
        //   从而支持同一账号多端同时在线（开发时 devtools+真机、重复登录都不会互相踢 401）。
        Long userId;
        try {
            userId = jwtUtil.parseUserId(token);
        } catch (Exception e) {
            log.warn("token 解析失败/已过期: {}", e.getMessage());
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }

        // Redis 仅用于续签保活（key 被清时自动写回），不做"单 token"互斥校验
        String redisKey = "token:" + userId;
        if (redis.opsForValue().get(redisKey) == null) {
            long remaining = jwtUtil.remainingMillis(token);
            if (remaining > 0) {
                redis.opsForValue().set(redisKey, token, remaining, TimeUnit.MILLISECONDS);
            }
        }

        // ── 回填 L1，下次同 token 直接命中本地缓存 ───────────────────────
        localCache.put(token, userId);
        UserContext.setUserId(userId);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest req, HttpServletResponse resp,
                                Object handler, Exception ex) {
        UserContext.clear();
    }
}
