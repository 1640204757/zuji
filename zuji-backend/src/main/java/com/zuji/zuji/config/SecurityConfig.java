package com.zuji.zuji.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * @Description: Spring Security 配置
 * @Author: HY
 * @Date 2026/5/24 00:21
 */
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http

                // 关闭 csrf
                .csrf(AbstractHttpConfigurer::disable)

                // 禁用默认登录页
                .formLogin(AbstractHttpConfigurer::disable)

                // 禁用 httpBasic
                .httpBasic(AbstractHttpConfigurer::disable)

                // session 无状态（JWT 必备）
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                // 权限配置
                .authorizeHttpRequests(authorize -> authorize

                        // Swagger / Knife4j 放行
                        .requestMatchers(
                                "/doc.html",
                                "/webjars/**",
                                "/v3/api-docs/**",
                                "/swagger-ui/**"
                        ).permitAll()

                        // 登录接口放行
                        .requestMatchers("/auth/**").permitAll()

                        // 其余接口全部放行：鉴权交给 JwtTokenInterceptor
                        .anyRequest().permitAll()
                );

        return http.build();
    }

    /** 管理员密码加密器（BCrypt） */
    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}