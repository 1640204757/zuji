package com.zuji.zuji.modules.comment.vo;

import lombok.Data;

import java.time.LocalDateTime;

/** 评论列表单条 */
@Data
public class CommentVO {
    private Long id;
    private String content;
    private LocalDateTime createTime;

    // 发布人
    private Long userId;
    private String nickname;
    private String avatar;
}
