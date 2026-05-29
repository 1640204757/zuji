package com.zuji.zuji.modules.checkin.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zuji.zuji.common.exception.BusinessException;
import com.zuji.zuji.common.page.PageResult;
import com.zuji.zuji.framework.security.UserContext;
import com.zuji.zuji.modules.checkin.dto.CheckinPublishRequest;
import com.zuji.zuji.modules.checkin.entity.Checkin;
import com.zuji.zuji.modules.checkin.mapper.CheckinMapper;
import com.zuji.zuji.modules.checkin.vo.*;
import com.zuji.zuji.modules.favorite.service.FavoriteService;
import com.zuji.zuji.modules.like.service.LikeService;
import com.zuji.zuji.modules.user.entity.User;
import com.zuji.zuji.modules.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class CheckinService {

    // ── Cache key prefixes ────────────────────────────────────────────────────
    private static final String KEY_MAP        = "checkin:map:";
    private static final String KEY_NEARBY     = "checkin:nearby:";
    private static final String KEY_HOT_CITY   = "checkin:hot-cities:";
    private static final String KEY_DETAIL     = "checkin:detail:";
    private static final String KEY_VIEW       = "checkin:view:";

    // ── Cache TTLs (seconds) ──────────────────────────────────────────────────
    private static final long TTL_MAP       = 120;   // 地图 marker: 2 min
    private static final long TTL_NEARBY    = 180;   // 周边: 3 min
    private static final long TTL_HOT_CITY  = 600;   // 热门城市: 10 min
    private static final long TTL_DETAIL    = 300;   // 详情: 5 min

    /** 累积 N 次浏览后才回写 DB，减少行锁争用 */
    private static final long VIEW_WRITEBACK_THRESHOLD = 20;

    private final CheckinMapper checkinMapper;
    private final UserMapper    userMapper;
    private final LikeService     likeService;
    private final FavoriteService favoriteService;
    private final RedisTemplate<String, Object> redis;
    private final ObjectMapper  objectMapper;

    // =========================================================================
    // 地图 marker 列表
    // =========================================================================

    /**
     * 地图 marker：带 Redis 缓存（2 min），使用窄列投影 SQL 减少网络传输
     */
    public List<MapMarkerVO> mapList(String city, int limit) {
        String cacheKey = KEY_MAP + (StringUtils.hasText(city) ? city : "_all") + ":" + limit;

        // 1. 读缓存
        Object cached = redis.opsForValue().get(cacheKey);
        if (cached != null) {
            return deserializeList(cached, MapMarkerVO.class);
        }

        // 2. MyBatis-Plus 列投影查询（只取地图展示需要的字段，不走 SELECT *）
        int safeLimit = Math.max(1, Math.min(limit, 500));
        List<Checkin> rows = checkinMapper.selectList(
                new LambdaQueryWrapper<Checkin>()
                        .select(Checkin::getId, Checkin::getTitle,
                                Checkin::getLatitude, Checkin::getLongitude,
                                Checkin::getType, Checkin::getCoverImage,
                                Checkin::getLocationName, Checkin::getScore,
                                Checkin::getLikeCount, Checkin::getCommentCount)
                        .eq(Checkin::getAuditStatus, (byte) 1)
                        .eq(StringUtils.hasText(city), Checkin::getCity, city)
                        .orderByDesc(Checkin::getCreateTime)
                        .last("LIMIT " + safeLimit));

        List<MapMarkerVO> result = rows.stream().map(c -> {
            MapMarkerVO v = new MapMarkerVO();
            BeanUtils.copyProperties(c, v);
            v.setCoverAvatar(c.getCoverImage());   // 直接用原图，不走第三方代理
            return v;
        }).toList();

        // 3. 写缓存
        redis.opsForValue().set(cacheKey, serializeList(result), TTL_MAP, TimeUnit.SECONDS);
        return result;
    }

    // =========================================================================
    // 详情
    // =========================================================================

    /**
     * 详情：Redis 缓存 5 min（缓存不含 liked，liked 是用户个性数据单独查）
     */
    public CheckinDetailVO detail(Long id) {
        String cacheKey = KEY_DETAIL + id;

        CheckinDetailVO vo = null;

        // 1. 读缓存（缓存里的 liked 字段为 null，需要后续补充）
        Object cached = redis.opsForValue().get(cacheKey);
        if (cached != null) {
            vo = deserialize(cached, CheckinDetailVO.class);
        }

        if (vo == null) {
            // 2. 缓存缺失 → 查库
            Checkin c = checkinMapper.selectById(id);
            if (c == null) throw new BusinessException("打卡不存在");

            vo = new CheckinDetailVO();
            BeanUtils.copyProperties(c, vo);

            User u = userMapper.selectById(c.getUserId());
            if (u != null) {
                CheckinDetailVO.UserBriefVO ub = new CheckinDetailVO.UserBriefVO();
                ub.setId(u.getId());
                ub.setNickname(u.getNickname());
                ub.setAvatar(u.getAvatar());
                vo.setUser(ub);
            }

            // 3. 写缓存（不包含 liked，缓存是公共的）
            redis.opsForValue().set(cacheKey, serialize(vo), TTL_DETAIL, TimeUnit.SECONDS);
        }

        // 4. 单独查当前用户的点赞/收藏状态（用户个性数据，不走公共缓存）
        vo.setLiked(likeService.isLiked(id));
        vo.setFavorited(favoriteService.isFavorited(id));

        // 5. 异步浏览计数（不阻塞当前请求）
        asyncIncrView(id);

        return vo;
    }

    /**
     * 异步浏览计数：Redis INCR 原子自增，每满 N 次才回写 DB 一次
     * @Async 需要主类上有 @EnableAsync
     */
    @Async
    public void asyncIncrView(Long checkinId) {
        try {
            String viewKey = KEY_VIEW + checkinId;
            Long count = redis.opsForValue().increment(viewKey);
            // 只在 key 首次创建时设 TTL，避免每次浏览都调用 EXPIRE
            if (count != null && count == 1) {
                redis.expire(viewKey, 7, TimeUnit.DAYS);
            }

            if (count != null && count % VIEW_WRITEBACK_THRESHOLD == 0) {
                // 每 N 次刷一次 DB
                Checkin upd = new Checkin().setId(checkinId);
                upd.setViewCount(count.intValue());
                checkinMapper.updateById(upd);
                log.debug("view writeback: checkinId={} count={}", checkinId, count);
            }
        } catch (Exception e) {
            log.warn("asyncIncrView failed for {}: {}", checkinId, e.getMessage());
        }
    }

    // =========================================================================
    // 周边推荐
    // =========================================================================

    /**
     * 周边推荐（旧接口兼容，不分页）
     */
    public List<NearbyPoiVO> nearby(String city, int limit) {
        // 旧接口少量调用，复用 nearbyPaged 第 1 页
        PageResult<NearbyPoiVO> page = nearbyPaged(city, 1, Math.min(limit, 50));
        return page.getRecords();
    }

    /**
     * 周边推荐 - 分页版（瀑布流无限滚）；Redis 缓存 3 min
     */
    public PageResult<NearbyPoiVO> nearbyPaged(String city, long page, long pageSize) {
        page     = Math.max(1, page);
        pageSize = Math.min(50, Math.max(1, pageSize));

        String cacheKey = KEY_NEARBY + (StringUtils.hasText(city) ? city : "_all")
                + ":" + page + ":" + pageSize;

        // 1. 读缓存（只缓存前 3 页，避免长尾浪费内存）
        if (page <= 3) {
            Object cached = redis.opsForValue().get(cacheKey);
            if (cached != null) {
                return deserialize(cached, new TypeReference<PageResult<NearbyPoiVO>>() {});
            }
        }

        // 2. 查库：关闭 COUNT 查询（无限滚动不需要总数），只查展示所需列
        Page<Checkin> p = new Page<>(page, pageSize, false);
        LambdaQueryWrapper<Checkin> w = new LambdaQueryWrapper<Checkin>()
                .select(Checkin::getId, Checkin::getTitle, Checkin::getType,
                        Checkin::getCoverImage, Checkin::getLocationName,
                        Checkin::getScore, Checkin::getLikeCount, Checkin::getCommentCount)
                .eq(Checkin::getAuditStatus, (byte) 1)
                .eq(StringUtils.hasText(city), Checkin::getCity, city)
                .orderByDesc(Checkin::getLikeCount);

        Page<Checkin> result = checkinMapper.selectPage(p, w);
        List<NearbyPoiVO> records = result.getRecords().stream().map(c -> {
            NearbyPoiVO v = new NearbyPoiVO();
            BeanUtils.copyProperties(c, v);
            return v;
        }).toList();

        // 用 records.size() < pageSize 判断是否还有下一页（无需 COUNT）
        boolean hasMore = records.size() == pageSize;
        PageResult<NearbyPoiVO> pageResult = PageResult.of(records, hasMore ? -1L : (page - 1) * pageSize + records.size(), page, pageSize);

        // 3. 写缓存（仅前 3 页）
        if (page <= 3) {
            redis.opsForValue().set(cacheKey, serialize(pageResult), TTL_NEARBY, TimeUnit.SECONDS);
        }

        return pageResult;
    }

    // =========================================================================
    // 热门城市
    // =========================================================================

    /**
     * 热门城市：聚合 SQL + Redis 缓存 10 min（统计数据变化慢）
     */
    public List<HotCityVO> hotCities(int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 50));
        String cacheKey = KEY_HOT_CITY + safeLimit;

        Object cached = redis.opsForValue().get(cacheKey);
        if (cached != null) {
            return deserializeList(cached, HotCityVO.class);
        }

        List<HotCityVO> result = checkinMapper.selectHotCities(safeLimit);
        redis.opsForValue().set(cacheKey, serializeList(result), TTL_HOT_CITY, TimeUnit.SECONDS);
        return result;
    }

    // =========================================================================
    // 我的打卡
    // =========================================================================

    /**
     * 当前用户发布的打卡（分页）：个人数据不缓存，实时读
     */
    public PageResult<NearbyPoiVO> myCheckins(long page, long pageSize) {
        Long uid = UserContext.getUserId();
        if (uid == null) throw new BusinessException("请先登录");
        page     = Math.max(1, page);
        pageSize = Math.min(50, Math.max(1, pageSize));

        // 关闭 COUNT 查询，只查展示所需列
        Page<Checkin> p = new Page<>(page, pageSize, false);
        Page<Checkin> result = checkinMapper.selectPage(p,
                new LambdaQueryWrapper<Checkin>()
                        .select(Checkin::getId, Checkin::getTitle, Checkin::getType,
                                Checkin::getCoverImage, Checkin::getLocationName,
                                Checkin::getScore, Checkin::getLikeCount, Checkin::getCommentCount)
                        .eq(Checkin::getUserId, uid)
                        .orderByDesc(Checkin::getCreateTime));

        List<NearbyPoiVO> records = result.getRecords().stream().map(c -> {
            NearbyPoiVO v = new NearbyPoiVO();
            BeanUtils.copyProperties(c, v);
            return v;
        }).toList();

        boolean hasMore = records.size() == pageSize;
        return PageResult.of(records, hasMore ? -1L : (page - 1) * pageSize + records.size(), page, pageSize);
    }

    /**
     * 当前用户统计：纯 SQL 聚合（不再全量加载到内存），实时读
     */
    public Map<String, Object> myStats() {
        Long uid = UserContext.getUserId();
        if (uid == null) throw new BusinessException("请先登录");

        // 一条 SQL 完成 COUNT / SUM / COUNT(DISTINCT city)，避免全量 select
        Map<String, Object> stats = checkinMapper.selectUserStats(uid);
        return stats != null ? stats : Map.of(
                "checkinCount", 0,
                "likeCount",    0,
                "commentCount", 0,
                "cityCount",    0);
    }

    // =========================================================================
    // 发布打卡（写后清缓存）
    // =========================================================================

    /**
     * 发布打卡：写库后清除地图 / 周边 / 热门城市相关缓存
     */
    public Long publish(CheckinPublishRequest req) {
        Long uid = UserContext.getUserId();
        if (uid == null) throw new BusinessException("请先登录");

        Checkin c = new Checkin();
        BeanUtils.copyProperties(req, c);
        c.setUserId(uid);
        c.setAuditStatus((byte) 1);    // dev 阶段自动通过
        c.setLikeCount(0);
        c.setFavoriteCount(0);
        c.setCommentCount(0);
        c.setViewCount(0);
        c.setCreateTime(LocalDateTime.now());
        if (c.getScore() == null) c.setScore(5);
        if (!StringUtils.hasText(c.getType())) c.setType("OTHER");

        checkinMapper.insert(c);

        // 清缓存（模式匹配删全部相关 key）
        evictPatterns(KEY_MAP + "*", KEY_NEARBY + "*", KEY_HOT_CITY + "*");

        return c.getId();
    }

    // =========================================================================
    // 搜索
    // =========================================================================

    /**
     * 区域搜索：按城市 / 地点名匹配（用于地图页"搜地点"）
     */
    public List<MapMarkerVO> search(String keyword, int limit) {
        if (!StringUtils.hasText(keyword)) return List.of();
        LambdaQueryWrapper<Checkin> w = new LambdaQueryWrapper<Checkin>()
                // 只查 MapMarkerVO 需要的列，避免 SELECT *
                .select(Checkin::getId, Checkin::getTitle,
                        Checkin::getLatitude, Checkin::getLongitude,
                        Checkin::getType, Checkin::getCoverImage,
                        Checkin::getLocationName, Checkin::getScore,
                        Checkin::getLikeCount, Checkin::getCommentCount)
                .eq(Checkin::getAuditStatus, (byte) 1)
                .and(q -> q.like(Checkin::getCity, keyword)
                          .or().like(Checkin::getLocationName, keyword)
                          .or().like(Checkin::getDistrict, keyword))
                .orderByDesc(Checkin::getLikeCount)
                .last("LIMIT " + Math.max(1, Math.min(limit, 100)));

        return checkinMapper.selectList(w).stream().map(c -> {
            MapMarkerVO v = new MapMarkerVO();
            BeanUtils.copyProperties(c, v);
            return v;
        }).toList();
    }

    // =========================================================================
    // 内部工具：序列化 / 反序列化 / 缓存清理
    // =========================================================================

    private String serialize(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            log.warn("serialize error: {}", e.getMessage());
            return null;
        }
    }

    private String serializeList(List<?> list) {
        return serialize(list);
    }

    private <T> T deserialize(Object raw, Class<T> clazz) {
        try {
            String json = raw.toString();
            return objectMapper.readValue(json, clazz);
        } catch (Exception e) {
            log.warn("deserialize error ({}): {}", clazz.getSimpleName(), e.getMessage());
            return null;
        }
    }

    private <T> T deserialize(Object raw, TypeReference<T> typeRef) {
        try {
            return objectMapper.readValue(raw.toString(), typeRef);
        } catch (Exception e) {
            log.warn("deserialize error: {}", e.getMessage());
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    private <T> List<T> deserializeList(Object raw, Class<T> elementClass) {
        try {
            return objectMapper.readValue(raw.toString(),
                    objectMapper.getTypeFactory().constructCollectionType(List.class, elementClass));
        } catch (Exception e) {
            log.warn("deserializeList error ({}): {}", elementClass.getSimpleName(), e.getMessage());
            return List.of();
        }
    }

    /**
     * 用 SCAN 游标批量删除匹配 pattern 的 key（非阻塞，安全用于生产）
     * 注意：KEYS 命令在大 key 空间下会阻塞 Redis，必须用 SCAN 代替
     */
    private void evictPatterns(String... patterns) {
        for (String pattern : patterns) {
            try {
                redis.execute((org.springframework.data.redis.core.RedisCallback<Void>) connection -> {
                    org.springframework.data.redis.core.ScanOptions opts =
                            org.springframework.data.redis.core.ScanOptions.scanOptions()
                                    .match(pattern).count(200).build();
                    try (var cursor = connection.scan(opts)) {
                        while (cursor.hasNext()) {
                            connection.del(cursor.next());
                        }
                    } catch (Exception e) {
                        log.warn("evict scan pattern={} failed: {}", pattern, e.getMessage());
                    }
                    return null;
                });
            } catch (Exception e) {
                log.warn("evict cache pattern={} failed: {}", pattern, e.getMessage());
            }
        }
    }
}
