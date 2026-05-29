package com.zuji.zuji.modules.geo.dto;

import lombok.Data;

import java.util.List;

@Data
public class AmapTextSearchResponse {
    private String status;   // "1" 成功 / "0" 失败
    private String info;
    private String count;
    private List<Poi> pois;

    @Data
    public static class Poi {
        private String id;
        private String name;
        private String address;
        private String cityname;
        private String adname;
        private String pname;
        private String location;   // "lng,lat"
        private String typecode;
        private String type;
    }
}
