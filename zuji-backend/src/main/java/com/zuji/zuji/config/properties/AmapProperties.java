package com.zuji.zuji.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 高德地图 WebService 配置
 * 申请：https://lbs.amap.com  → 创建应用 → Web 服务 → 获取 Key
 */
@Data
@Component
@ConfigurationProperties(prefix = "amap")
public class AmapProperties {
    /** Web 服务 Key（不是 JS Key） */
    private String key;
    /** POI 搜索接口 */
    private String placeUrl = "https://restapi.amap.com/v3/place/text";
}
