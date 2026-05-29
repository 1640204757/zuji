package com.zuji.zuji.modules.user.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class BindPhoneRequest {

    /** 小程序端 getPhoneNumber 拿到的一次性 code */
    @NotBlank(message = "code 不能为空")
    private String code;
}
