package com.zuji.zuji.modules.checkin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CheckinPublishRequest {
    @NotBlank(message = "标题不能为空")
    private String title;

    private String content;
    private String locationName;
    private String address;
    private String province;
    private String city;
    private String district;

    @NotNull(message = "纬度必填")
    private BigDecimal latitude;
    @NotNull(message = "经度必填")
    private BigDecimal longitude;

    /** SCENIC / FOOD / HOTEL / ACTIVITY / OTHER */
    private String type = "OTHER";

    /** 1-5 */
    private Integer score = 5;

    @NotBlank(message = "封面图必填")
    private String coverImage;
}
