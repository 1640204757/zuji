-- ============================================================
-- 管理端初始化 SQL
-- 执行前确认数据库: USE zuji;
-- ============================================================

-- 1. 管理员账号表
CREATE TABLE IF NOT EXISTS `admin` (
    `id`              BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `username`        VARCHAR(50)  NOT NULL UNIQUE COMMENT '登录用户名',
    `password`        VARCHAR(100) NOT NULL COMMENT 'BCrypt 加密密码',
    `nickname`        VARCHAR(50)  DEFAULT '管理员' COMMENT '显示昵称',
    `role`            VARCHAR(20)  NOT NULL DEFAULT 'ADMIN' COMMENT 'SUPER_ADMIN / ADMIN',
    `status`          TINYINT(1)   NOT NULL DEFAULT 1 COMMENT '1=正常 0=禁用',
    `create_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `last_login_time` DATETIME     DEFAULT NULL,
    INDEX idx_username (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理员账号';

-- 2. checkin 表补充 reject_reason 字段
--    MySQL 5.7 不支持 ADD COLUMN IF NOT EXISTS，已执行过请跳过此句
ALTER TABLE `checkin`
    ADD COLUMN `reject_reason` VARCHAR(200) DEFAULT NULL COMMENT '管理端拒绝原因'
    AFTER `audit_status`;

-- ============================================================
-- 注意：初始管理员账号 (admin / admin123) 由 AdminInitializer 在
--       Spring Boot 启动时自动写入，无需手动 INSERT。
-- ============================================================
-- 验证：SELECT id, username, role, status FROM admin;
-- 登录：POST /admin/auth/login  { "username": "admin", "password": "admin123" }
