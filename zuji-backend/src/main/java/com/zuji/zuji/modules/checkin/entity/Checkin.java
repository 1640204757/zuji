package com.zuji.zuji.modules.checkin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Accessors(chain = true)
@TableName("checkin")
public class Checkin {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String title;
    private String content;
    private String locationName;
    private String address;
    private String province;
    private String city;
    private String district;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private String type;          // SCENIC/FOOD/HOTEL/ACTIVITY/OTHER
    private Integer score;
    private String coverImage;
    private Integer likeCount;
    private Integer favoriteCount;
    private Integer commentCount;
    private Integer viewCount;
    private Byte   auditStatus;
    private String rejectReason;     // 管理端拒绝原因（可为 null）
    private LocalDateTime createTime;
}
