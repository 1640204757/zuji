package com.zuji.zuji.modules.user.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * @Description:
 * @Author: HY
 * @Date 2026/5/24 14:57
 */
@Data
public class UserUpdateRequest {

    @Size(max = 50)
    private String nickname;
    @Size(max = 255)
    private String avatar;
    @Size(max = 255)
    private String signature;
    private Byte gender;

    /** 手机号：不传或传空字符串表示不修改；传了就必须是合法的 11 位手机号 */
    @Pattern(regexp = "^$|^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;
}
