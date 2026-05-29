package com.zuji.zuji.modules.checkin.vo;

import lombok.Data;

/** 周边推荐 (瀑布流卡片) */
@Data
public class NearbyPoiVO {
    private Long id;
    private String title;
    private String type;
    private String coverImage;
    private String locationName;
    private Integer score;
    private Integer likeCount;
    private Integer commentCount;
}
