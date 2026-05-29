package com.zuji.zuji.modules.favorite.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.zuji.zuji.framework.security.UserContext;
import com.zuji.zuji.modules.checkin.entity.Checkin;
import com.zuji.zuji.modules.checkin.mapper.CheckinMapper;
import com.zuji.zuji.modules.favorite.entity.Favorite;
import com.zuji.zuji.modules.favorite.mapper.FavoriteMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class FavoriteService {

    private final FavoriteMapper  favoriteMapper;
    private final CheckinMapper   checkinMapper;

    /**
     * 收藏/取消收藏，返回当前是否已收藏
     */
    @Transactional
    public boolean toggle(Long checkinId) {
        Long uid = UserContext.getUserId();
        boolean exists = favoriteMapper.exists(
                new LambdaQueryWrapper<Favorite>()
                        .eq(Favorite::getUserId, uid)
                        .eq(Favorite::getCheckinId, checkinId));

        if (exists) {
            // 取消收藏
            favoriteMapper.delete(new LambdaQueryWrapper<Favorite>()
                    .eq(Favorite::getUserId, uid)
                    .eq(Favorite::getCheckinId, checkinId));
            checkinMapper.update(null, new UpdateWrapper<Checkin>()
                    .eq("id", checkinId)
                    .setSql("favorite_count = GREATEST(0, favorite_count - 1)"));
            return false;
        } else {
            // 收藏
            favoriteMapper.insert(new Favorite()
                    .setUserId(uid)
                    .setCheckinId(checkinId));
            checkinMapper.update(null, new UpdateWrapper<Checkin>()
                    .eq("id", checkinId)
                    .setSql("favorite_count = favorite_count + 1"));
            return true;
        }
    }

    /**
     * 查询当前用户是否已收藏某打卡
     */
    public boolean isFavorited(Long checkinId) {
        Long uid = UserContext.getUserId();
        if (uid == null) return false;
        return favoriteMapper.exists(
                new LambdaQueryWrapper<Favorite>()
                        .eq(Favorite::getUserId, uid)
                        .eq(Favorite::getCheckinId, checkinId));
    }

    /**
     * 我收藏的打卡列表（分页，每页12条）
     */
    public List<Checkin> myFavorites(int page) {
        Long uid = UserContext.getUserId();
        int offset = (Math.max(1, page) - 1) * 12;

        // 先查收藏记录，按时间倒序
        List<Favorite> favs = favoriteMapper.selectList(
                new LambdaQueryWrapper<Favorite>()
                        .eq(Favorite::getUserId, uid)
                        .orderByDesc(Favorite::getCreateTime)
                        .last("LIMIT 12 OFFSET " + offset));

        if (favs.isEmpty()) return Collections.emptyList();

        List<Long> checkinIds = favs.stream()
                .map(Favorite::getCheckinId).collect(Collectors.toList());

        // 批量查打卡
        List<Checkin> checkins = checkinMapper.selectList(
                new LambdaQueryWrapper<Checkin>()
                        .select(Checkin::getId, Checkin::getTitle,
                                Checkin::getCoverImage, Checkin::getLikeCount,
                                Checkin::getCommentCount)
                        .in(Checkin::getId, checkinIds)
                        .eq(Checkin::getAuditStatus, (byte) 1));

        // 按收藏顺序排列（保持时间倒序）
        return checkinIds.stream()
                .map(id -> checkins.stream()
                        .filter(c -> c.getId().equals(id))
                        .findFirst().orElse(null))
                .filter(c -> c != null)
                .collect(Collectors.toList());
    }
}
