package com.zuji.zuji.modules.like.vo;

import lombok.Data;

import java.time.LocalDateTime;

/** 别人赞了我的打卡 → 一条记录 */
@Data
public class ReceivedLikeVO {
    private Long   userId;        // 点赞人 ID
    private String nickname;      // 点赞人昵称
    private String avatar;        // 点赞人头像
    private Long   checkinId;     // 被赞的打卡 ID
    private String checkinTitle;  // 被赞的打卡标题
    private String checkinCover;  // 被赞的打卡封面
    private LocalDateTime likeTime;
}
