package com.zuji.zuji.modules.admin.init;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zuji.zuji.modules.admin.entity.Admin;
import com.zuji.zuji.modules.admin.mapper.AdminMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 应用启动时确保初始管理员账号存在。
 * <p>
 * 规则：
 * 1. admin 不存在 → 创建（密码 admin123）
 * 2. admin 存在且密码是历史遗留的错误 hash → 一次性重置为 admin123
 * 3. admin 存在且密码是任何其他值（包括用户自己改过的密码）→ 不做任何修改
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AdminInitializer implements CommandLineRunner {

    /** 上一版本写入数据库的无效 BCrypt hash，需要一次性修复 */
    private static final String LEGACY_WRONG_HASH =
            "$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBpwTTyFPsvVUO";

    private final AdminMapper adminMapper;
    private final BCryptPasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        Admin admin = adminMapper.selectOne(
                new LambdaQueryWrapper<Admin>().eq(Admin::getUsername, "admin"));

        if (admin == null) {
            // ── 情况 1：首次部署，创建初始账号 ──────────────────────────────
            Admin newAdmin = new Admin()
                    .setUsername("admin")
                    .setPassword(passwordEncoder.encode("hanyi20051102"))
                    .setNickname("超级管理员")
                    .setRole("SUPER_ADMIN")
                    .setStatus((byte) 1);
            adminMapper.insert(newAdmin);
            log.info("[AdminInitializer] 初始管理员账号已创建  username=admin");

        } else if (LEGACY_WRONG_HASH.equals(admin.getPassword())) {
            // ── 情况 2：发现旧版错误 hash，一次性修复 ──────────────────────
            admin.setPassword(passwordEncoder.encode("hanyi20051102"));
            adminMapper.updateById(admin);
            log.warn("[AdminInitializer] 旧版错误 hash 已修复并升级密码，请重新登录");

        } else if (passwordEncoder.matches("admin123", admin.getPassword())) {
            // ── 情况 3：密码仍是旧版默认 admin123，一次性升级 ────────────────
            admin.setPassword(passwordEncoder.encode("hanyi20051102"));
            adminMapper.updateById(admin);
            log.info("[AdminInitializer] 默认密码已升级，请使用新密码重新登录");

        } else {
            // ── 情况 4：已自定义密码，不做任何修改 ──────────────────────────
        }
    }
}
