package com.zuji.zuji.modules.user.service.impl;

import com.zuji.zuji.common.exception.BusinessException;
import com.zuji.zuji.modules.user.dto.UserUpdateRequest;
import com.zuji.zuji.modules.user.entity.User;
import com.zuji.zuji.modules.user.mapper.UserMapper;
import com.zuji.zuji.modules.user.service.UserService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * <p>
 * 用户表 服务实现类
 * </p>
 *
 * @author HY
 * @since 2026-05-24
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Override
    @Transactional
    public void updateProfile(Long userId, UserUpdateRequest req) {
        // 先查当前数据（用于手机号次数校验）
        User current = getById(userId);

        // 构建更新对象
        User update = new User();
        BeanUtils.copyProperties(req, update);
        update.setId(userId);

        // ── 手机号修改次数限制 ─────────────────────────────────
        String newPhone = req.getPhone();
        if (newPhone != null && !newPhone.isBlank()) {
            String oldPhone = current.getPhone() == null ? "" : current.getPhone();
            if (!newPhone.equals(oldPhone)) {
                // 确实要换成不同的手机号
                int usedCount = current.getPhoneChangeCount() == null ? 0 : current.getPhoneChangeCount();
                if (usedCount >= 2) {
                    throw new BusinessException("手机号最多修改2次，已无法继续修改");
                }
                update.setPhoneChangeCount(usedCount + 1);
            } else {
                // 和当前手机号一样，不计次数，也不重复写
                update.setPhone(null);
            }
        } else {
            // 前端传了空字符串 / 未传 → 不改手机号
            update.setPhone(null);
        }
        // ─────────────────────────────────────────────────────

        updateById(update);
    }
}
