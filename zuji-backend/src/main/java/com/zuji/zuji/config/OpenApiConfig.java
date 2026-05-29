package com.zuji.zuji.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @Description:
 * @Author: HY
 * @Date 2026/5/8 09:12
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("「足迹」旅游地图打卡平台-API开发文档")
                        .description("基于 Spring Boot 3 + MyBatis-Plus 的轻量级旅游社区平台后端接口")
                        .version("1.0.0"))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }

    @Bean
    public GroupedOpenApi userApi() {
        return GroupedOpenApi.builder()
                .group("01.用户与认证模块")
                .pathsToMatch("/auth/**", "/user/**")
                .build();
    }

    @Bean
    public GroupedOpenApi checkinApi() {
        return GroupedOpenApi.builder()
                .group("02.打卡与地图模块")
                .pathsToMatch("/checkin/**", "/footprint/**")
                .build();
    }
}

