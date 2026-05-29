package com.zuji.zuji.modules.user.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * 微信 phonenumber.getPhoneNumber 响应
 */
@Data
public class WxPhoneResponse {

    private Integer errcode;
    private String  errmsg;

    @JsonProperty("phone_info")
    private PhoneInfo phoneInfo;

    @Data
    public static class PhoneInfo {
        /** 带区号的手机号，如 +8613800138000 */
        @JsonProperty("phoneNumber")
        private String phoneNumber;

        /** 纯手机号（不含国家区号） */
        @JsonProperty("purePhoneNumber")
        private String purePhoneNumber;

        @JsonProperty("countryCode")
        private String countryCode;
    }
}
