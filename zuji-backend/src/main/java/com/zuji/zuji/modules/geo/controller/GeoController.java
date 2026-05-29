package com.zuji.zuji.modules.geo.controller;

import com.zuji.zuji.common.result.Result;
import com.zuji.zuji.modules.geo.service.GeoService;
import com.zuji.zuji.modules.geo.vo.GeoSearchVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "03-地理编码")
@RestController
@RequestMapping("/geo")
@RequiredArgsConstructor
public class GeoController {

    private final GeoService geoService;

    @Operation(summary = "关键词搜索 POI（高德）")
    @GetMapping("/search")
    public Result<List<GeoSearchVO>> search(@RequestParam String keyword,
                                            @RequestParam(required = false) String city) {
        return Result.success(geoService.search(keyword, city));
    }
}
