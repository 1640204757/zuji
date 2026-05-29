package com.zuji.zuji.modules.checkin.vo;

import lombok.Data;

@Data
public class HotCityVO {
    private String name;
    private Long count;
    private String cover;   // 该城市某条打卡的封面图，用作城市卡背景
}
