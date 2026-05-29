package com.zuji.zuji.modules.user.controller;

import com.zuji.zuji.common.result.Result;
import com.zuji.zuji.framework.security.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * 用户在线状态：基于 Redis 心跳
 *  - 前端每 30 秒调一次 /presence/ping，Redis key TTL 60 秒
 *  - 任何端可查 /presence/online?ids=1,2,3 拿到当下在线情况
 */
@Tag(name = "01-认证 · 在线状态")
@RestController
@RequestMapping("/presence")
@RequiredArgsConstructor
public class PresenceController {

    private static final String KEY = "user:online:";
    private static final Duration TTL = Duration.ofSeconds(60);

    private final RedisTemplate<String, Object> redis;

    @Operation(summary = "心跳：刷新当前用户在线 TTL")
    @PostMapping("/ping")
    public Result<Void> ping() {
        Long uid = UserContext.getUserId();
        if (uid == null) return Result.success(null);
        redis.opsForValue().set(KEY + uid, "1", TTL);
        return Result.success(null);
    }

    @Operation(summary = "批量查询在线状态")
    @GetMapping("/online")
    public Result<Map<String, Boolean>> online(@RequestParam String ids) {
        Map<String, Boolean> map = new HashMap<>();
        for (String id : ids.split(",")) {
            id = id.trim();
            if (id.isEmpty()) continue;
            Boolean has = redis.hasKey(KEY + id);
            map.put(id, has != null && has);
        }
        return Result.success(map);
    }
}
