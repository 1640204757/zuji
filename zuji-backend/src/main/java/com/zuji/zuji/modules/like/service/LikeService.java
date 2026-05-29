package com.zuji.zuji.modules.like.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.zuji.zuji.common.exception.BusinessException;
import com.zuji.zuji.framework.security.UserContext;
import com.zuji.zuji.modules.checkin.entity.Checkin;
import com.zuji.zuji.modules.checkin.mapper.CheckinMapper;
import com.zuji.zuji.modules.like.entity.CheckinLike;
import com.zuji.zuji.modules.like.mapper.CheckinLikeMapper;
import com.zuji.zuji.modules.like.vo.MyLikedVO;
import com.zuji.zuji.modules.like.vo.ReceivedLikeVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class LikeService {

    /** Redis key 前缀：用户对某个打卡的点赞状态，TTL 1 小时 */
    private static final String KEY_LIKED = "like:status:";

    private final CheckinLikeMapper likeMapper;
    private final CheckinMapper     checkinMapper;
    private final RedisTemplate<String, Object> redis;

    /**
     * 点赞 / 取消点赞（切换）
     * @return true = 点赞成功，false = 取消成功
     */
    @Transactional
    public boolean toggle(Long checkinId) {
        Long uid = UserContext.getUserId();
        if (uid == null) throw new BusinessException("请先登录");

        String cacheKey = KEY_LIKED + uid + ":" + checkinId;
        boolean alreadyLiked = isLikedInternal(uid, checkinId, cacheKey);

        if (alreadyLiked) {
            // ── 取消点赞 ──────────────────────────────────
            likeMapper.delete(new LambdaQueryWrapper<CheckinLike>()
                    .eq(CheckinLike::getUserId, uid)
                    .eq(CheckinLike::getCheckinId, checkinId));
            updateLikeCount(checkinId, -1);
            redis.opsForValue().set(cacheKey, "0", 1, TimeUnit.HOURS);
            return false;
        } else {
            // ── 点赞 ──────────────────────────────────────
            try {
                CheckinLike like = new CheckinLike()
                        .setUserId(uid)
                        .setCheckinId(checkinId)
                        .setCreateTime(LocalDateTime.now());
                likeMapper.insert(like);
            } catch (Exception e) {
                // 唯一键冲突：并发重复点赞，幂等忽略
                log.warn("重复点赞忽略 uid={} checkinId={}", uid, checkinId);
                redis.opsForValue().set(cacheKey, "1", 1, TimeUnit.HOURS);
                return true;
            }
            updateLikeCount(checkinId, +1);
            redis.opsForValue().set(cacheKey, "1", 1, TimeUnit.HOURS);
            return true;
        }
    }

    /**
     * 查询当前用户是否已点赞（带 Redis 缓存，减少 DB 读）
     */
    public boolean isLiked(Long checkinId) {
        Long uid = UserContext.getUserId();
        if (uid == null) return false;
        String cacheKey = KEY_LIKED + uid + ":" + checkinId;
        return isLikedInternal(uid, checkinId, cacheKey);
    }

    // ── 内部：优先读缓存，缓存缺失时查 DB 并回填 ────────────────────
    private boolean isLikedInternal(Long uid, Long checkinId, String cacheKey) {
        Object cached = redis.opsForValue().get(cacheKey);
        if (cached != null) return "1".equals(cached.toString());

        boolean exists = likeMapper.selectCount(new LambdaQueryWrapper<CheckinLike>()
                .eq(CheckinLike::getUserId, uid)
                .eq(CheckinLike::getCheckinId, checkinId)) > 0;
        redis.opsForValue().set(cacheKey, exists ? "1" : "0", 1, TimeUnit.HOURS);
        return exists;
    }

    // =========================================================================
    // 列表查询
    // =========================================================================

    /**
     * 别人赞了我的打卡（最多 100 条）
     */
    public List<ReceivedLikeVO> receivedLikes() {
        Long uid = UserContext.getUserId();
        if (uid == null) throw new BusinessException("请先登录");
        return likeMapper.selectReceivedLikes(uid, 100);
    }

    /**
     * 我点赞过的打卡（分页，每页 12 条）
     */
    public List<MyLikedVO> myLiked(int page) {
        Long uid = UserContext.getUserId();
        if (uid == null) throw new BusinessException("请先登录");
        int size   = 12;
        int offset = (Math.max(1, page) - 1) * size;
        return likeMapper.selectMyLiked(uid, size, offset);
    }

    // ── 原子更新 like_count（UpdateWrapper.setSql，无需先 SELECT） ──
    private void updateLikeCount(Long checkinId, int delta) {
        // GREATEST(0, like_count ± 1) 保证不出现负数，单条 UPDATE，无额外 SELECT
        String expr = delta > 0
                ? "like_count = like_count + 1"
                : "like_count = GREATEST(0, like_count - 1)";
        checkinMapper.update(null,
                new UpdateWrapper<Checkin>()
                        .eq("id", checkinId)
                        .setSql(expr));

        // 使 detail 缓存失效
        try {
            redis.delete("checkin:detail:" + checkinId);
        } catch (Exception e) {
            log.warn("evict detail cache failed: {}", e.getMessage());
        }
    }
}
