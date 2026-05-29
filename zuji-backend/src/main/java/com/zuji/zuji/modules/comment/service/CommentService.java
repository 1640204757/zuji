package com.zuji.zuji.modules.comment.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.zuji.zuji.common.exception.BusinessException;
import com.zuji.zuji.framework.security.UserContext;
import com.zuji.zuji.modules.checkin.entity.Checkin;
import com.zuji.zuji.modules.checkin.mapper.CheckinMapper;
import com.zuji.zuji.modules.comment.dto.CommentPublishRequest;
import com.zuji.zuji.modules.comment.entity.Comment;
import com.zuji.zuji.modules.comment.mapper.CommentMapper;
import com.zuji.zuji.modules.comment.vo.CommentReceivedVO;
import com.zuji.zuji.modules.comment.vo.CommentVO;
import com.zuji.zuji.modules.user.entity.User;
import com.zuji.zuji.modules.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentMapper commentMapper;
    private final CheckinMapper checkinMapper;
    private final UserMapper userMapper;

    /** 获取打卡的评论列表（按时间正序，最多100条） */
    public List<CommentVO> list(Long checkinId) {
        List<Comment> comments = commentMapper.selectList(
                new LambdaQueryWrapper<Comment>()
                        .eq(Comment::getCheckinId, checkinId)
                        .orderByAsc(Comment::getCreateTime)
                        .last("LIMIT 100"));

        if (comments.isEmpty()) return List.of();

        // 批量查用户信息
        List<Long> userIds = comments.stream().map(Comment::getUserId).distinct().toList();
        Map<Long, User> userMap = userMapper.selectList(
                new LambdaQueryWrapper<User>().in(User::getId, userIds))
                .stream().collect(Collectors.toMap(User::getId, u -> u));

        List<CommentVO> result = new ArrayList<>();
        for (Comment c : comments) {
            CommentVO vo = new CommentVO();
            vo.setId(c.getId());
            vo.setContent(c.getContent());
            vo.setCreateTime(c.getCreateTime());
            vo.setUserId(c.getUserId());
            User u = userMap.get(c.getUserId());
            if (u != null) {
                vo.setNickname(u.getNickname());
                vo.setAvatar(u.getAvatar());
            }
            result.add(vo);
        }
        return result;
    }

    /** 别人评论了我的打卡（最多 100 条，按时间倒序） */
    public List<CommentReceivedVO> received() {
        Long uid = UserContext.getUserId();
        if (uid == null) throw new BusinessException("请先登录");
        return commentMapper.selectReceivedComments(uid, 100);
    }

    /** 发布评论，同时 checkin.comment_count +1 */
    @Transactional
    public void publish(CommentPublishRequest req) {
        Long uid = UserContext.getUserId();
        if (uid == null) throw new BusinessException("请先登录");

        // 校验打卡是否存在（exists() 只走索引，比 selectCount 更轻量）
        boolean exists = checkinMapper.exists(
                new LambdaQueryWrapper<Checkin>()
                        .eq(Checkin::getId, req.getCheckinId()));
        if (!exists) throw new BusinessException("打卡不存在");

        Comment c = new Comment();
        c.setCheckinId(req.getCheckinId());
        c.setUserId(uid);
        c.setContent(req.getContent().trim());
        c.setReplyCommentId(0L);
        c.setRootCommentId(0L);
        c.setCreateTime(LocalDateTime.now());
        commentMapper.insert(c);

        // comment_count 原子自增（UpdateWrapper.setSql，不需要先 SELECT 实体）
        checkinMapper.update(null,
                new UpdateWrapper<Checkin>()
                        .eq("id", req.getCheckinId())
                        .setSql("comment_count = comment_count + 1"));
    }
}
