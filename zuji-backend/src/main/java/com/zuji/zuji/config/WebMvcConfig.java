package com.zuji.zuji.config;

import com.zuji.zuji.config.properties.UploadProperties;
import com.zuji.zuji.framework.interceptor.AdminJwtInterceptor;
import com.zuji.zuji.framework.interceptor.JwtTokenInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * @Description: 注册 JWT 拦截器 + 上传文件静态访问
 * @Author: HY
 * @Date 2026/5/9 14:57
 */
@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    private final JwtTokenInterceptor jwtTokenInterceptor;
    private final AdminJwtInterceptor adminJwtInterceptor;
    private final UploadProperties uploadProps;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // ── 普通用户 JWT 拦截器（排除 /admin/** 由独立拦截器处理）──────────────
        registry.addInterceptor(jwtTokenInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/auth/**",
                        "/admin/**",      // 管理端由 AdminJwtInterceptor 接管
                        "/health",
                        "/doc.html",
                        "/webjars/**",
                        "/swagger-ui/**",
                        "/swagger-ui.html",
                        "/v3/api-docs/**",
                        "/swagger-resources/**",
                        "/favicon.ico",
                        "/files/**"
                );

        // ── 管理端 JWT 拦截器（放行登录接口）────────────────────────────────
        registry.addInterceptor(adminJwtInterceptor)
                .addPathPatterns("/admin/**")
                .excludePathPatterns("/admin/auth/login");
    }

    /** /files/** → 本地 upload 目录 */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler(uploadProps.getUrlPrefix() + "/**")
                .addResourceLocations("file:" + uploadProps.getDir() + "/");
    }
}
