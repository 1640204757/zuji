package com.zuji.zuji.modules.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.time.LocalDateTime;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * <p>
 * 用户表
 * </p>
 *
 * @author HY
 * @since 2026-05-24
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("user")
@Schema(name = "User", description = "用户表")
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "微信唯一标识openid")
    @TableField("openid")
    private String openid;

    @Schema(description = "用户昵称")
    @TableField("nickname")
    private String nickname;

    @Schema(description = "头像链接")
    @TableField("avatar")
    private String avatar;

    @Schema(description = "个性签名")
    @TableField("signature")
    private String signature;

    @Schema(description = "手机号")
    @TableField("phone")
    private String phone;

    @Schema(description = "是否管理员：0-否，1-是")
    @TableField("is_admin")
    private Integer isAdmin;

    @Schema(description = "手机号修改次数（最多2次）")
    @TableField("phone_change_count")
    private Integer phoneChangeCount;

    @Schema(description = "性别：0-未知，1-男，2-女")
    @TableField("gender")
    private Byte gender;

    @Schema(description = "账号状态：0-禁用，1-正常")
    @TableField("status")
    private Byte status;

    @Schema(description = "最后登录时间")
    @TableField("last_login_time")
    private LocalDateTime lastLoginTime;

    @Schema(description = "注册时间")
    @TableField("create_time")
    private LocalDateTime createTime;
}
