package com.zuji.zuji.modules.admin.vo;

import lombok.Data;

import java.time.LocalDateTime;

/** 管理端评论列表 VO */
@Data
public class AdminCommentVO {
    private Long   id;
    private String content;
    private LocalDateTime createTime;

    /** 评论者信息 */
    private Long   userId;
    private String userNickname;
    private String userAvatar;

    /** 所属打卡信息 */
    private Long   checkinId;
    private String checkinTitle;
}
