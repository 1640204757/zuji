package com.zuji.zuji.modules.user.vo;

import com.zuji.zuji.modules.user.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * @Description:
 * @Author: HY
 * @Date 2026/5/24 01:32
 */
@Data
@AllArgsConstructor
public class LoginVo {
    private String token;
    private User user;
}
