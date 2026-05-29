package com.zuji.zuji.modules.admin.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zuji.zuji.common.exception.BusinessException;
import com.zuji.zuji.config.properties.JwtProperties;
import com.zuji.zuji.framework.security.AdminContext;
import com.zuji.zuji.framework.security.JwtUtil;
import com.zuji.zuji.modules.admin.dto.AdminLoginRequest;
import com.zuji.zuji.modules.admin.dto.ChangePasswordRequest;
import com.zuji.zuji.modules.admin.entity.Admin;
import com.zuji.zuji.modules.admin.mapper.AdminMapper;
import com.zuji.zuji.modules.admin.vo.AdminLoginVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminAuthService {

    private final AdminMapper        adminMapper;
    private final JwtUtil            jwtUtil;
    private final RedisTemplate<String, Object> redis;
    private final JwtProperties      jwtProps;
    private final BCryptPasswordEncoder passwordEncoder;

    /**
     * 管理员登录
     */
    public AdminLoginVO login(AdminLoginRequest req) {
        // 1. 查账号
        Admin admin = adminMapper.selectOne(
                new LambdaQueryWrapper<Admin>()
                        .eq(Admin::getUsername, req.getUsername())
                        .eq(Admin::getStatus, (byte) 1));
        if (admin == null) {
            throw new BusinessException("账号不存在或已禁用");
        }

        // 2. 校验密码（BCrypt）
        if (!passwordEncoder.matches(req.getPassword(), admin.getPassword())) {
            throw new BusinessException("密码错误");
        }

        // 3. 签发 JWT（type=admin），写 Redis（key: admin:token:{adminId}）
        String token = jwtUtil.generate(admin.getId(), "admin");
        redis.opsForValue().set("admin:token:" + admin.getId(), token, jwtProps.getTtl());

        // 4. 更新最后登录时间
        admin.setLastLoginTime(LocalDateTime.now());
        adminMapper.updateById(admin);

        log.info("admin login: id={} username={}", admin.getId(), admin.getUsername());
        return new AdminLoginVO(token, admin.getId(), admin.getUsername(),
                admin.getNickname(), admin.getRole());
    }

    /**
     * 退出登录：删除 Redis token
     */
    public void logout() {
        Long adminId = AdminContext.getAdminId();
        if (adminId != null) {
            redis.delete("admin:token:" + adminId);
        }
    }

    /**
     * 当前管理员信息
     */
    public Admin info() {
        Long adminId = AdminContext.getAdminId();
        Admin admin = adminMapper.selectById(adminId);
        if (admin != null) {
            admin.setPassword(null); // 不返回密码
        }
        return admin;
    }

    /**
     * 修改密码
     */
    public void changePassword(ChangePasswordRequest req) {
        Long adminId = AdminContext.getAdminId();
        Admin admin = adminMapper.selectById(adminId);
        if (admin == null) {
            throw new BusinessException("账号不存在");
        }
        if (!passwordEncoder.matches(req.getOldPassword(), admin.getPassword())) {
            throw new BusinessException("原密码错误");
        }
        if (req.getOldPassword().equals(req.getNewPassword())) {
            throw new BusinessException("新密码不能与原密码相同");
        }
        admin.setPassword(passwordEncoder.encode(req.getNewPassword()));
        adminMapper.updateById(admin);

        // 修改密码后踢出当前登录，让用户重新登录
        redis.delete("admin:token:" + adminId);
        log.info("admin changed password: id={}", adminId);
    }
}
