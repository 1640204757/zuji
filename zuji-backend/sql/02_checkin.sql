-- ============================================================
-- 打卡模块表 + 种子数据（武汉周边）
-- ============================================================
USE zuji;

-- ---------- 打卡表 ----------
CREATE TABLE IF NOT EXISTS checkin (
    id             BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id        BIGINT       NOT NULL COMMENT '发布用户',
    title          VARCHAR(100) COMMENT '打卡标题',
    content        VARCHAR(500) COMMENT '打卡文案',
    location_name  VARCHAR(255) COMMENT '地点名称',
    address        VARCHAR(255) COMMENT '详细地址',
    province       VARCHAR(50)  COMMENT '省份',
    city           VARCHAR(50)  COMMENT '城市',
    district       VARCHAR(50)  COMMENT '区县',
    latitude       DECIMAL(10,6) COMMENT '纬度',
    longitude      DECIMAL(10,6) COMMENT '经度',
    type           VARCHAR(20)   COMMENT 'SCENIC/FOOD/HOTEL/ACTIVITY/OTHER',
    score          INT DEFAULT 5,
    cover_image    VARCHAR(255),
    like_count     INT DEFAULT 0,
    favorite_count INT DEFAULT 0,
    comment_count  INT DEFAULT 0,
    view_count     INT DEFAULT 0,
    audit_status   TINYINT DEFAULT 1 COMMENT '0待审 1通过 2拒绝',
    create_time    DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_city (city),
    INDEX idx_create_time (create_time)
) COMMENT '打卡表';

CREATE TABLE IF NOT EXISTS checkin_image (
    id         BIGINT PRIMARY KEY AUTO_INCREMENT,
    checkin_id BIGINT       NOT NULL,
    image_url  VARCHAR(255),
    sort_no    INT DEFAULT 0,
    INDEX idx_checkin_id (checkin_id)
) COMMENT '打卡图片表';

-- ---------- 种子数据 ----------
-- 假设至少有 user.id = 1
INSERT INTO checkin (user_id, title, content, location_name, address, province, city, district,
                     latitude, longitude, type, score, cover_image, like_count, favorite_count, comment_count) VALUES
(1, '江风夜渡 · 江汉关', '夜晚的两江交汇处，灯火把整座城摊在水面上，比白天还震撼。', '江汉关博物馆', '武汉市江岸区沿江大道129号', '湖北省', '武汉市', '江岸区', 30.591234, 114.304567, 'SCENIC', 5, 'https://images.unsplash.com/photo-1542931287-023b922fa89b?w=400', 328, 64, 32),
(1, '户部巷小吃街', '热干面、三鲜豆皮、糊汤粉，一条街吃到撑。', '户部巷', '武汉市武昌区户部巷', '湖北省', '武汉市', '武昌区', 30.555000, 114.300000, 'FOOD', 4, 'https://images.unsplash.com/photo-1565299624946-b28f40a0ae38?w=400', 2103, 412, 198),
(1, '东湖绿道骑行', '一圈 28 公里，秋天落叶满地，骑车飞起来。', '东湖绿道', '武汉市洪山区东湖路', '湖北省', '武汉市', '洪山区', 30.557890, 114.385000, 'ACTIVITY', 5, 'https://images.unsplash.com/photo-1488646953014-85cb44e25828?w=400', 1502, 320, 89),
(1, '昙华林文创小店', '武汉的鼓浪屿，老建筑配独立咖啡馆。', '昙华林', '武汉市武昌区昙华林街', '湖北省', '武汉市', '武昌区', 30.553210, 114.310000, 'SCENIC', 4, 'https://images.unsplash.com/photo-1518105779142-d975f22f1b0a?w=400', 712, 154, 41),
(1, '黎黄陂路咖啡馆', '一条街全是老租界建筑改的咖啡馆，下午茶圣地。', '黎黄陂路', '武汉市江岸区黎黄陂路', '湖北省', '武汉市', '江岸区', 30.594000, 114.295000, 'FOOD', 5, 'https://images.unsplash.com/photo-1554118811-1e0d58224f24?w=400', 654, 187, 56),
(1, '武大樱花季', '三月底四月初的武大，全国最值得跑一趟。', '武汉大学', '武汉市武昌区珞珈山', '湖北省', '武汉市', '武昌区', 30.535000, 114.362000, 'SCENIC', 5, 'https://images.unsplash.com/photo-1522383225653-ed111181a951?w=400', 3201, 920, 412),
(1, '光谷步行街夜景', '霓虹和欧式建筑，晚上比白天好看。', '光谷步行街', '武汉市洪山区珞喻路', '湖北省', '武汉市', '洪山区', 30.500000, 114.405000, 'SCENIC', 4, 'https://images.unsplash.com/photo-1519501025264-65ba15a82390?w=400', 891, 201, 78),
(1, '黄鹤楼下的茶馆', '听一段评书喝一壶茶，半天就过了。', '黄鹤楼', '武汉市武昌区蛇山西山坡特1号', '湖北省', '武汉市', '武昌区', 30.545000, 114.302000, 'FOOD', 4, 'https://images.unsplash.com/photo-1495474472287-4d71bcdd2085?w=400', 612, 143, 67),
(1, '山里老裁缝铺还在', '推开木门像走进九十年代，老人戴老花镜踩缝纫机。', '老街', '河南省信阳市某老街', '河南省', '信阳市', '浉河区', 31.785000, 114.030000, 'OTHER', 5, 'https://images.unsplash.com/photo-1452780212940-6f5c0d14d848?w=400', 142, 38, 19),
(1, '通山杜鹃花海', '一路上山，杜鹃像粉色的潮水从脚下漫上来。', '九宫山', '湖北省咸宁市通山县九宫山', '湖北省', '咸宁市', '通山县', 29.840000, 114.320000, 'SCENIC', 5, 'https://images.unsplash.com/photo-1490750967868-88aa4486c946?w=400', 521, 132, 47);
