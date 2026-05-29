package com.zuji.zuji.modules.geo.vo;

import lombok.Data;

import java.math.BigDecimal;

/** 地理编码搜索结果 */
@Data
public class GeoSearchVO {
    private String name;
    private String address;
    private String city;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private String type;
}
