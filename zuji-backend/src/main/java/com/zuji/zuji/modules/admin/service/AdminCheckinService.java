package com.zuji.zuji.modules.admin.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zuji.zuji.common.exception.BusinessException;
import com.zuji.zuji.common.page.PageResult;
import com.zuji.zuji.modules.admin.vo.AdminCheckinVO;
import com.zuji.zuji.modules.checkin.entity.Checkin;
import com.zuji.zuji.modules.checkin.mapper.CheckinMapper;
import com.zuji.zuji.modules.user.entity.User;
import com.zuji.zuji.modules.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminCheckinService {

    private final CheckinMapper checkinMapper;
    private final UserMapper    userMapper;
    private final RedisTemplate<String, Object> redis;

    // ── 列表查询 ─────────────────────────────────────────────────────────────

    /**
     * 打卡列表（分页）
     *
     * @param auditStatus null=全部，0=待审，1=已通过，2=已拒绝
     * @param keyword     标题关键词（可为空）
     */
    public PageResult<AdminCheckinVO> list(Byte auditStatus, String keyword,
                                           long page, long pageSize) {
        page     = Math.max(1, page);
        pageSize = Math.min(50, Math.max(1, pageSize));

        LambdaQueryWrapper<Checkin> w = new LambdaQueryWrapper<Checkin>()
                .eq(auditStatus != null, Checkin::getAuditStatus, auditStatus)
                .like(StringUtils.hasText(keyword), Checkin::getTitle, keyword)
                .orderByDesc(Checkin::getCreateTime);

        // 关闭 COUNT（分页不需要总数）
        Page<Checkin> p = new Page<>(page, pageSize, false);
        Page<Checkin> result = checkinMapper.selectPage(p, w);

        List<AdminCheckinVO> records = assembleVOs(result.getRecords());

        boolean hasMore = records.size() == pageSize;
        return PageResult.of(records,
                hasMore ? -1L : (page - 1) * pageSize + records.size(),
                page, pageSize);
    }

    /**
     * 待审核列表（快捷入口，等价于 list(0, null, page, pageSize)）
     */
    public PageResult<AdminCheckinVO> pending(long page, long pageSize) {
        return list((byte) 0, null, page, pageSize);
    }

    // ── 审核操作 ─────────────────────────────────────────────────────────────

    /**
     * 通过审核：auditStatus → 1，清对应缓存
     */
    public void approve(Long checkinId) {
        assertExists(checkinId);
        checkinMapper.update(null,
                new UpdateWrapper<Checkin>()
                        .eq("id", checkinId)
                        .set("audit_status", 1));
        evictCheckinCaches(checkinId);
        log.info("admin approve checkinId={}", checkinId);
    }

    /**
     * 拒绝：auditStatus → 2，清缓存
     *
     * @param reason 拒绝原因（存 reject_reason 字段，可为空）
     */
    public void reject(Long checkinId, String reason) {
        assertExists(checkinId);
        UpdateWrapper<Checkin> w = new UpdateWrapper<Checkin>()
                .eq("id", checkinId)
                .set("audit_status", 2);
        if (StringUtils.hasText(reason)) {
            w.set("reject_reason", reason);
        }
        checkinMapper.update(null, w);
        evictCheckinCaches(checkinId);
        log.info("admin reject checkinId={} reason={}", checkinId, reason);
    }

    /**
     * 强制下架：将已通过的打卡重新设为拒绝（对用户端隐藏）
     */
    public void takeDown(Long checkinId) {
        reject(checkinId, "违规内容，已下架");
    }

    /**
     * 强制删除（物理删除，谨慎使用）
     */
    public void forceDelete(Long checkinId) {
        assertExists(checkinId);
        checkinMapper.deleteById(checkinId);
        evictCheckinCaches(checkinId);
        log.warn("admin forceDelete checkinId={}", checkinId);
    }

    // ── 内部工具 ──────────────────────────────────────────────────────────────

    private void assertExists(Long checkinId) {
        if (!checkinMapper.exists(new LambdaQueryWrapper<Checkin>()
                .eq(Checkin::getId, checkinId))) {
            throw new BusinessException("打卡不存在");
        }
    }

    /** 批量组装 VO（一次 IN 查用户，避免 N+1） */
    private List<AdminCheckinVO> assembleVOs(List<Checkin> checkins) {
        if (checkins.isEmpty()) return List.of();

        List<Long> uids = checkins.stream().map(Checkin::getUserId).distinct().toList();
        Map<Long, User> userMap = userMapper.selectList(
                new LambdaQueryWrapper<User>().in(User::getId, uids))
                .stream().collect(Collectors.toMap(User::getId, u -> u));

        return checkins.stream().map(c -> {
            AdminCheckinVO vo = new AdminCheckinVO();
            vo.setId(c.getId());
            vo.setTitle(c.getTitle());
            vo.setType(c.getType());
            vo.setCoverImage(c.getCoverImage());
            vo.setCity(c.getCity());
            vo.setLocationName(c.getLocationName());
            vo.setScore(c.getScore());
            vo.setLikeCount(c.getLikeCount());
            vo.setCommentCount(c.getCommentCount());
            vo.setViewCount(c.getViewCount());
            vo.setAuditStatus(c.getAuditStatus());
            vo.setRejectReason(c.getRejectReason());
            vo.setCreateTime(c.getCreateTime());
            vo.setUserId(c.getUserId());
            User u = userMap.get(c.getUserId());
            if (u != null) {
                vo.setUserNickname(u.getNickname());
                vo.setUserAvatar(u.getAvatar());
            }
            return vo;
        }).toList();
    }

    /**
     * 管理员查看打卡详情（含完整 content、用户信息）
     */
    public AdminCheckinVO detail(Long checkinId) {
        Checkin c = checkinMapper.selectById(checkinId);
        if (c == null) throw new BusinessException("打卡不存在");

        User u = userMapper.selectById(c.getUserId());

        AdminCheckinVO vo = new AdminCheckinVO();
        vo.setId(c.getId());
        vo.setTitle(c.getTitle());
        vo.setContent(c.getContent());
        vo.setType(c.getType());
        vo.setCoverImage(c.getCoverImage());
        vo.setCity(c.getCity());
        vo.setLocationName(c.getLocationName());
        vo.setAddress(c.getAddress());
        vo.setScore(c.getScore());
        vo.setLikeCount(c.getLikeCount());
        vo.setCommentCount(c.getCommentCount());
        vo.setViewCount(c.getViewCount());
        vo.setAuditStatus(c.getAuditStatus());
        vo.setRejectReason(c.getRejectReason());
        vo.setCreateTime(c.getCreateTime());
        vo.setUserId(c.getUserId());
        if (u != null) {
            vo.setUserNickname(u.getNickname());
            vo.setUserAvatar(u.getAvatar());
        }
        return vo;
    }

    /** 清除与该打卡相关的 Redis 缓存 */
    private void evictCheckinCaches(Long checkinId) {
        try {
            redis.delete("checkin:detail:" + checkinId);
        } catch (Exception e) {
            log.warn("evict checkin cache failed: {}", e.getMessage());
        }
    }
}
