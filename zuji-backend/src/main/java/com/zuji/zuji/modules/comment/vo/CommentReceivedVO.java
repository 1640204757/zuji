package com.zuji.zuji.modules.comment.vo;

import lombok.Data;

import java.time.LocalDateTime;

/** 别人评论了我的打卡 → 一条记录 */
@Data
public class CommentReceivedVO {
    private Long   commenterId;    // 评论人 ID
    private String nickname;       // 评论人昵称
    private String avatar;         // 评论人头像
    private String content;        // 评论内容
    private Long   checkinId;      // 被评论的打卡 ID
    private String checkinTitle;   // 被评论的打卡标题
    private String checkinCover;   // 被评论的打卡封面
    private LocalDateTime commentTime;
}
