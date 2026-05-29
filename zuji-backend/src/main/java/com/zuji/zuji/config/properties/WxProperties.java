package com.zuji.zuji.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 微信小程序配置：对应 application.yml 中 wx.* 前缀
 */
@Data
@Component
@ConfigurationProperties(prefix = "wx")
public class WxProperties {
    /** 小程序 AppID */
    private String appid;
    /** 小程序 AppSecret */
    private String secret;
    /** code2Session 接口地址 */
    private String loginUrl;
}
