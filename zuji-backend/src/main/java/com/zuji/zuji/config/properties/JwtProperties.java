package com.zuji.zuji.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * JWT 配置：对应 application.yml 中 jwt.* 前缀
 */
@Data
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {
    /** 签名密钥（至少 32 字符，HS256） */
    private String secret;
    /** Token 有效期，yml 用 Duration 字面量，如 7d */
    private Duration ttl;
}
