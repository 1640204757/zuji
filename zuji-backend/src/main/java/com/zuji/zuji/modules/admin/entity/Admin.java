package com.zuji.zuji.modules.admin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * 管理员账号（独立于普通用户，密码用 BCrypt 加密）
 */
@Data
@Accessors(chain = true)
@TableName("admin")
public class Admin {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 登录用户名 */
    private String username;

    /** BCrypt 加密后的密码 */
    private String password;

    /** 显示昵称 */
    private String nickname;

    /** 角色：SUPER_ADMIN / ADMIN */
    private String role;

    /** 状态：1=正常 0=禁用 */
    private Byte status;

    private LocalDateTime createTime;
    private LocalDateTime lastLoginTime;
}
