package com.zuji.zuji.modules.user.service;

import com.zuji.zuji.modules.user.dto.UserUpdateRequest;
import com.zuji.zuji.modules.user.entity.User;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 用户表 服务类
 * </p>
 *
 * @author HY
 * @since 2026-05-24
 */
public interface UserService extends IService<User> {

    /**
     * 更新用户资料（含手机号修改次数限制：最多2次）
     */
    void updateProfile(Long userId, UserUpdateRequest req);
}
