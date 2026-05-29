package com.zuji.zuji.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.client.RestClient;

import java.util.List;

/**
 * @Description: RestClient 配置（用于调用微信等外部 HTTP 接口）
 * @Author: HY
 * @Date 2026/5/24 00:57
 */
@Configuration
public class RestClientConfig {

    @Bean
    public RestClient restClient(ObjectMapper objectMapper) {
        // 1. 完美保留你原有的超时时间配置（连接5s，读取10s）
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000);   // 连接超时 5s
        factory.setReadTimeout(10000);     // 读取超时 10s

        // 2. 核心修复：创建 Jackson 消息转换器，并让它支持微信返回的 text/plain 格式
        MappingJackson2HttpMessageConverter jacksonConverter = new MappingJackson2HttpMessageConverter(objectMapper);
        jacksonConverter.setSupportedMediaTypes(List.of(
                MediaType.APPLICATION_JSON,
                MediaType.TEXT_PLAIN,   // 👈 重点：告诉 RestClient 看到 text/plain 也要用 JSON 格式去解析
                MediaType.TEXT_HTML
        ));

        // 3. 构建最终的 RestClient，把超时机制和微信转换器一起配进去
        return RestClient.builder()
                .requestFactory(factory)
                .messageConverters(converters -> converters.add(0, jacksonConverter)) // 👈 塞入转换器并置顶
                .build();
    }
}