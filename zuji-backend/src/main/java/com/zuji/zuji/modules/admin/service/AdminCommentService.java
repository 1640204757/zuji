package com.zuji.zuji.modules.admin.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zuji.zuji.common.exception.BusinessException;
import com.zuji.zuji.common.page.PageResult;
import com.zuji.zuji.modules.admin.vo.AdminCommentVO;
import com.zuji.zuji.modules.checkin.entity.Checkin;
import com.zuji.zuji.modules.checkin.mapper.CheckinMapper;
import com.zuji.zuji.modules.comment.entity.Comment;
import com.zuji.zuji.modules.comment.mapper.CommentMapper;
import com.zuji.zuji.modules.user.entity.User;
import com.zuji.zuji.modules.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminCommentService {

    private final CommentMapper  commentMapper;
    private final CheckinMapper  checkinMapper;
    private final UserMapper     userMapper;

    // ── 列表查询 ─────────────────────────────────────────────────────────────

    /**
     * 评论列表（分页）
     *
     * @param checkinId 按打卡筛选（可为 null）
     * @param keyword   内容关键词（可为空）
     */
    public PageResult<AdminCommentVO> list(Long checkinId, String keyword,
                                           long page, long pageSize) {
        page     = Math.max(1, page);
        pageSize = Math.min(50, Math.max(1, pageSize));

        LambdaQueryWrapper<Comment> w = new LambdaQueryWrapper<Comment>()
                .eq(checkinId != null, Comment::getCheckinId, checkinId)
                .like(StringUtils.hasText(keyword), Comment::getContent, keyword)
                .orderByDesc(Comment::getCreateTime);

        Page<Comment> p      = new Page<>(page, pageSize, false);
        Page<Comment> result = commentMapper.selectPage(p, w);

        List<AdminCommentVO> records = assembleVOs(result.getRecords());
        boolean hasMore = records.size() == pageSize;
        return PageResult.of(records,
                hasMore ? -1L : (page - 1) * pageSize + records.size(),
                page, pageSize);
    }

    // ── 删除操作 ─────────────────────────────────────────────────────────────

    /**
     * 删除单条评论（物理删除 + comment_count -1）
     */
    @Transactional
    public void delete(Long commentId) {
        Comment comment = commentMapper.selectById(commentId);
        if (comment == null) throw new BusinessException("评论不存在");

        commentMapper.deleteById(commentId);

        // comment_count 原子自减（不小于 0）
        checkinMapper.update(null,
                new UpdateWrapper<Checkin>()
                        .eq("id", comment.getCheckinId())
                        .setSql("comment_count = GREATEST(0, comment_count - 1)"));

        log.info("admin delete comment id={} checkinId={}", commentId, comment.getCheckinId());
    }

    /**
     * 批量删除评论（物理删除 + 各自 comment_count -1）
     */
    @Transactional
    public void batchDelete(List<Long> ids) {
        if (CollectionUtils.isEmpty(ids)) throw new BusinessException("ids 不能为空");

        // 查出要删的评论（获取 checkinId 用于更新计数）
        List<Comment> comments = commentMapper.selectList(
                new LambdaQueryWrapper<Comment>().in(Comment::getId, ids));
        if (comments.isEmpty()) return;

        commentMapper.deleteBatchIds(ids);

        // 按 checkinId 分组，各自做一次 UPDATE
        Map<Long, Long> countByCheckin = comments.stream()
                .collect(Collectors.groupingBy(Comment::getCheckinId, Collectors.counting()));
        countByCheckin.forEach((cid, cnt) ->
                checkinMapper.update(null,
                        new UpdateWrapper<Checkin>()
                                .eq("id", cid)
                                .setSql("comment_count = GREATEST(0, comment_count - " + cnt + ")")));

        log.info("admin batch delete {} comments", ids.size());
    }

    // ── 内部工具 ──────────────────────────────────────────────────────────────

    private List<AdminCommentVO> assembleVOs(List<Comment> comments) {
        if (comments.isEmpty()) return List.of();

        // 批量查用户
        List<Long> uids = comments.stream().map(Comment::getUserId).distinct().toList();
        Map<Long, User> userMap = userMapper.selectList(
                new LambdaQueryWrapper<User>().in(User::getId, uids))
                .stream().collect(Collectors.toMap(User::getId, u -> u));

        // 批量查打卡标题（title 可能为 null，用 getOrDefault 兜底）
        List<Long> cids = comments.stream().map(Comment::getCheckinId).distinct().toList();
        Map<Long, String> checkinTitleMap = checkinMapper.selectList(
                new LambdaQueryWrapper<Checkin>()
                        .select(Checkin::getId, Checkin::getTitle)
                        .in(Checkin::getId, cids))
                .stream().collect(Collectors.toMap(
                        Checkin::getId,
                        c -> c.getTitle() != null ? c.getTitle() : "（无标题）"));

        return comments.stream().map(c -> {
            AdminCommentVO vo = new AdminCommentVO();
            vo.setId(c.getId());
            vo.setContent(c.getContent());
            vo.setCreateTime(c.getCreateTime());
            vo.setCheckinId(c.getCheckinId());
            vo.setCheckinTitle(checkinTitleMap.get(c.getCheckinId()));
            vo.setUserId(c.getUserId());
            User u = userMap.get(c.getUserId());
            if (u != null) {
                vo.setUserNickname(u.getNickname());
                vo.setUserAvatar(u.getAvatar());
            }
            return vo;
        }).toList();
    }
}
