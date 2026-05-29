package com.zuji.zuji.modules.checkin.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 打卡详情（含发布用户） */
@Data
public class CheckinDetailVO {
    private Long id;
    private String title;
    private String content;
    private String type;
    private Integer score;
    private String coverImage;
    private String locationName;
    private String address;
    private String city;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private Integer likeCount;
    private Integer favoriteCount;
    private Integer commentCount;
    private Integer viewCount;
    private LocalDateTime createTime;

    /** 当前登录用户是否已点赞 */
    private Boolean liked;
    /** 当前登录用户是否已收藏 */
    private Boolean favorited;

    // 嵌套发布人
    private UserBriefVO user;

    @Data
    public static class UserBriefVO {
        private Long id;
        private String nickname;
        private String avatar;
    }
}
