package com.zuji.zuji.modules.admin.vo;

import lombok.Data;

import java.time.LocalDateTime;

/** 管理端打卡列表 VO（detail 接口复用，content/address 仅详情填充） */
@Data
public class AdminCheckinVO {
    private Long   id;
    private String title;
    private String content;     // 详情接口填充
    private String type;
    private String coverImage;
    private String city;
    private String locationName;
    private String address;     // 详情接口填充
    private Integer score;
    private Integer likeCount;
    private Integer commentCount;
    private Integer viewCount;
    private Byte    auditStatus;   // 0=待审 1=通过 2=拒绝
    private String  rejectReason;
    private LocalDateTime createTime;

    /** 发布者信息 */
    private Long   userId;
    private String userNickname;
    private String userAvatar;
}
