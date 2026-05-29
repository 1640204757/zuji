package com.zuji.zuji.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "upload")
public class UploadProperties {
    /** 本地存储根目录 */
    private String dir;
    /** 对外访问 URL 前缀（不带域名） */
    private String urlPrefix;
    /** 固定的对外 base URL，如 http://192.168.1.100:9011；配置后忽略 request host */
    private String baseUrl;
}
