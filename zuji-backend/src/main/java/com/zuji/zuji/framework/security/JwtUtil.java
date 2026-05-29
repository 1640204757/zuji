package com.zuji.zuji.framework.security;

import com.zuji.zuji.config.properties.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * @Description:
 * @Author: HY
 * @Date 2026/5/24 01:18
 */
@Component
public class JwtUtil {


    private final JwtProperties props;

    public JwtUtil(JwtProperties props) {
        this.props = props;
    }

    private SecretKey key(){
        return Keys.hmacShaKeyFor(props.getSecret().getBytes(StandardCharsets.UTF_8));
    }

    /** 默认签发普通用户 token（type=user），兼容旧调用 */
    public String generate(Long userId){
        return generate(userId, "user");
    }

    /**
     * 签发带身份类型的 token
     * @param id    用户ID 或 管理员ID
     * @param type  "user"（小程序用户）/ "admin"（后台管理端）
     */
    public String generate(Long id, String type){
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .subject(String.valueOf(id))
                .claim("type", type)
                .issuedAt(new Date(now))
                .expiration(new Date(now + props.getTtl().toMillis()))
                .signWith(key())
                .compact();
    }

    public Long parseUserId(String token){
        return Long.valueOf(parseClaims(token).getSubject());
    }

    /** 解析全部声明（验签 + 过期校验，过期会抛异常）；供拦截器读取 subject + type */
    public Claims parseClaims(String token){
        return Jwts.parser().verifyWith(key()).build()
                .parseSignedClaims(token).getPayload();
    }

    /** 读取 token 身份类型；旧 token 无该字段时默认按 user 处理 */
    public String parseType(String token){
        Object t = parseClaims(token).get("type");
        return t == null ? "user" : t.toString();
    }

    /** 返回 token 的剩余有效毫秒数（已过期返回 0） */
    public long remainingMillis(String token) {
        Claims c = Jwts.parser().verifyWith(key()).build()
                .parseSignedClaims(token).getPayload();
        long remaining = c.getExpiration().getTime() - System.currentTimeMillis();
        return Math.max(remaining, 0);
    }
}
