package com.zuji.zuji.modules.admin.vo;

import lombok.Data;

@Data
public class AdminUserVO {
    private Long    id;
    private String  nickname;
    private String  avatar;
    private String  phone;
    private Boolean isAdmin;
    private String  lastLoginTime;
}
