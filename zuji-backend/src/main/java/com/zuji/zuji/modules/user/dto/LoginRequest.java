package com.zuji.zuji.modules.user.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * @Description:
 * @Author: HY
 * @Date 2026/5/24 01:31
 */
@Data
public class LoginRequest {
    @NotBlank(message = "code 不能为空")
    private String code;
}
