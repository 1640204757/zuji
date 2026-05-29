package com.zuji.zuji.modules.checkin.vo;

import lombok.Data;

import java.math.BigDecimal;

/** 地图 marker 轻量 VO */
@Data
public class MapMarkerVO {
    private Long id;
    private String title;
    private String type;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private String coverImage;
    /** 圆形白边头像版（专用于地图 marker，由 wsrv.nl 实时生成） */
    private String coverAvatar;
    private Integer likeCount;
}
