package com.zuji.zuji.modules.user.dto;

import lombok.Data;

/**
 * @Description:
 * @Author: HY
 * @Date 2026/5/24 00:55
 */
@Data
public class WxSessionResponse {
    private String openid;
    private String session_key;
    private String unionid;
    private Integer errcode;
    private String errmsg;
}
