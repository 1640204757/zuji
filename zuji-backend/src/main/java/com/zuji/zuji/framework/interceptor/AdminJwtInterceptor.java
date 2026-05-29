package com.zuji.zuji.framework.interceptor;

import com.zuji.zuji.common.exception.BusinessException;
import com.zuji.zuji.common.result.ResultCode;
import com.zuji.zuji.framework.security.AdminContext;
import com.zuji.zuji.framework.security.JwtUtil;
import com.zuji.zuji.framework.security.UserContext;
import com.zuji.zuji.modules.user.entity.User;
import com.zuji.zuji.modules.user.mapper.UserMapper;
import io.jsonwebtoken.Claims;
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
 * 管理端 JWT 拦截器（保护所有 /admin/** 接口）
 *
 * 支持两种管理员身份：
 *  1. 后台管理端（Vue）：登录走 admin 表，token 内 type=admin → 直接放行
 *  2. 小程序管理员：用普通用户 token（type=user）→ 必须 user.is_admin=1 才放行，
 *     否则返回 403。杜绝普通用户绕过界面直接调 /admin/** 接口。
 *
 * 不再做"单 token"互斥校验（JWT 验签 + 未过期即有效），支持多端同时在线。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AdminJwtInterceptor implements HandlerInterceptor {

    private static final String HEADER = "Authorization";
    private static final String PREFIX = "Bearer ";

    private final JwtUtil jwtUtil;
    private final RedisTemplate<String, Object> redis;
    private final UserMapper userMapper;

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse resp, Object handler) {
        String header = req.getHeader(HEADER);
        if (!StringUtils.hasText(header) || !header.startsWith(PREFIX)) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        String token = header.substring(PREFIX.length());

        // JWT 解析（验签 + 过期校验，过期会抛异常）
        Claims claims;
        try {
            claims = jwtUtil.parseClaims(token);
        } catch (Exception e) {
            log.warn("admin token 解析失败/已过期: {}", e.getMessage());
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        Long id = Long.valueOf(claims.getSubject());
        String type = claims.get("type") != null ? claims.get("type").toString() : "user";

        if ("admin".equals(type)) {
            // ── 后台管理端管理员：直接放行 ──────────────────────────────
            renewRedis("admin:token:" + id, token);
            AdminContext.setAdminId(id);
        } else {
            // ── 小程序用户：必须是管理员（is_admin=1）──────────────────
            User u = userMapper.selectById(id);
            if (u == null || u.getIsAdmin() == null || u.getIsAdmin() != 1) {
                log.warn("非管理员用户尝试访问管理端接口: userId={}", id);
                throw new BusinessException(ResultCode.FORBIDDEN);
            }
            AdminContext.setAdminId(id);
            // 同时写 UserContext，让 ReservationService.checkNotSelf 能识别"本人"
            UserContext.setUserId(id);
        }
        return true;
    }

    /** Redis key 不存在时按剩余有效期写回，仅用于保活，不做互斥校验 */
    private void renewRedis(String redisKey, String token) {
        if (redis.opsForValue().get(redisKey) == null) {
            long remaining = jwtUtil.remainingMillis(token);
            if (remaining > 0) {
                redis.opsForValue().set(redisKey, token, remaining, TimeUnit.MILLISECONDS);
            }
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest req, HttpServletResponse resp,
                                Object handler, Exception ex) {
        AdminContext.clear();
        UserContext.clear();
    }
}
