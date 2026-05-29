-- ============================================================
-- 预约模块初始化 SQL  (zuji 数据库)
-- 首次执行前确认: USE zuji;
-- ============================================================

-- 1. user 表补充 phone、is_admin、phone_change_count 字段
--    若已执行过请跳过对应行
ALTER TABLE `user`
    ADD COLUMN `phone`              VARCHAR(20)  DEFAULT NULL COMMENT '手机号'                    AFTER `signature`,
    ADD COLUMN `is_admin`           TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '是否管理员 0-否 1-是' AFTER `phone`,
    ADD COLUMN `phone_change_count` TINYINT      NOT NULL DEFAULT 0 COMMENT '手机号修改次数上限2次'  AFTER `is_admin`;

-- 2. 预约记录表
CREATE TABLE IF NOT EXISTS `reservation` (
    `id`              BIGINT        NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `user_id`         BIGINT        DEFAULT NULL         COMMENT '预约用户ID（未登录为NULL）',
    `person_count`    INT           NOT NULL DEFAULT 1   COMMENT '预约人数',
    `contact_name`    VARCHAR(50)   NOT NULL             COMMENT '校内联系人姓名',
    `contact_phone`   VARCHAR(20)   NOT NULL             COMMENT '校内联系人电话',
    `booker_name`     VARCHAR(50)   NOT NULL             COMMENT '预约人姓名',
    `booker_phone`    VARCHAR(20)   NOT NULL             COMMENT '预约人联系电话',
    `visit_date`      DATE          NOT NULL             COMMENT '到访日期',
    `status`          TINYINT(1)    NOT NULL DEFAULT 0   COMMENT '0-待核销 1-已核销 2-已取消',
    `verify_admin_id` BIGINT        DEFAULT NULL         COMMENT '核销管理员ID',
    `verify_time`     DATETIME      DEFAULT NULL         COMMENT '核销时间',
    `remark`          VARCHAR(200)  DEFAULT NULL         COMMENT '备注',
    `create_time`     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_user_id   (`user_id`),
    INDEX idx_visit_date(`visit_date`),
    INDEX idx_status    (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约记录';

-- ============================================================
-- 验证：DESCRIBE reservation;
--        SELECT id, phone, is_admin FROM user LIMIT 5;
-- ============================================================
