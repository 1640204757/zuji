-- ============================================================
-- 足迹后端 · 性能索引清单
-- 执行前请先 EXPLAIN 确认现有索引，避免重复创建
-- ============================================================

-- 1. 地图 marker / 周边推荐：最高频查询
--    WHERE audit_status = 1 [AND city = ?] ORDER BY create_time DESC / like_count DESC
ALTER TABLE checkin ADD INDEX IF NOT EXISTS idx_audit_city_create   (audit_status, city, create_time DESC);
ALTER TABLE checkin ADD INDEX IF NOT EXISTS idx_audit_city_like     (audit_status, city, like_count  DESC);

-- 2. 热门城市分组统计
--    WHERE audit_status = 1 AND city IS NOT NULL AND city != '' GROUP BY city
ALTER TABLE checkin ADD INDEX IF NOT EXISTS idx_audit_city          (audit_status, city);

-- 3. 我的打卡：user_id + create_time
ALTER TABLE checkin ADD INDEX IF NOT EXISTS idx_user_create         (user_id, create_time DESC);

-- 4. 详情直接 selectById（主键已有索引，无需额外创建）

-- 5. 搜索 LIKE：前缀 LIKE 可用索引，避免全表扫描
--    (中文分词搜索推荐 FULLTEXT，当前数据量小暂用普通索引)
ALTER TABLE checkin ADD INDEX IF NOT EXISTS idx_location_name       (location_name(50));
ALTER TABLE checkin ADD INDEX IF NOT EXISTS idx_city                (city(30));

-- 6. 评论表：按 checkin_id + create_time 排序
ALTER TABLE comment ADD INDEX IF NOT EXISTS idx_checkin_create      (checkin_id, create_time DESC);

-- 7. 用户表：openid 唯一（登录时查）
ALTER TABLE user ADD UNIQUE INDEX IF NOT EXISTS uk_openid            (openid);

-- ============================================================
-- 验证索引使用情况（执行后检查 type != ALL）
-- ============================================================
-- EXPLAIN SELECT id, title, latitude, longitude, type, cover_image, location_name, score, like_count, comment_count
--   FROM checkin WHERE audit_status = 1 ORDER BY create_time DESC LIMIT 100;
-- EXPLAIN SELECT city, COUNT(*) FROM checkin WHERE audit_status=1 AND city IS NOT NULL GROUP BY city ORDER BY 2 DESC LIMIT 10;
-- EXPLAIN SELECT * FROM checkin WHERE user_id = 1 ORDER BY create_time DESC LIMIT 20;
