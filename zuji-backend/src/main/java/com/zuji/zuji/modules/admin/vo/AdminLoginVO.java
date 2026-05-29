package com.zuji.zuji.modules.admin.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AdminLoginVO {
    private String token;
    private Long   adminId;
    private String username;
    private String nickname;
    private String role;
}
