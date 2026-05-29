-- 收藏表
CREATE TABLE IF NOT EXISTS `favorite` (
    `id`          BIGINT   NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `user_id`     BIGINT   NOT NULL COMMENT '用户ID',
    `checkin_id`  BIGINT   NOT NULL COMMENT '打卡ID',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY `uk_user_checkin` (`user_id`, `checkin_id`),
    INDEX `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏';
