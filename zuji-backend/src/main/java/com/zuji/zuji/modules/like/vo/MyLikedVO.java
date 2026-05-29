package com.zuji.zuji.modules.like.vo;

import lombok.Data;

import java.time.LocalDateTime;

/** 我点赞过的打卡 → 一条记录 */
@Data
public class MyLikedVO {
    private Long   id;
    private String title;
    private String coverImage;
    private Integer likeCount;
    private Integer commentCount;
    private String city;
    private LocalDateTime likeTime;   // 我点赞的时间
}
