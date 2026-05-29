package com.zuji.zuji.modules.checkin.controller;

import com.zuji.zuji.common.page.PageResult;
import com.zuji.zuji.common.result.Result;
import com.zuji.zuji.modules.checkin.dto.CheckinPublishRequest;
import com.zuji.zuji.modules.checkin.service.CheckinService;
import com.zuji.zuji.modules.checkin.vo.CheckinDetailVO;
import com.zuji.zuji.modules.checkin.vo.HotCityVO;
import com.zuji.zuji.modules.checkin.vo.MapMarkerVO;
import com.zuji.zuji.modules.checkin.vo.NearbyPoiVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "02-打卡")
@RestController
@RequestMapping("/checkin")
@RequiredArgsConstructor
public class CheckinController {

    private final CheckinService checkinService;

    @Operation(summary = "地图 marker 列表")
    @GetMapping("/map")
    public Result<List<MapMarkerVO>> map(@RequestParam(required = false) String city,
                                         @RequestParam(defaultValue = "80") int limit) {
        return Result.success(checkinService.mapList(city, limit));
    }

    @Operation(summary = "打卡详情")
    @GetMapping("/{id}")
    public Result<CheckinDetailVO> detail(@PathVariable Long id) {
        return Result.success(checkinService.detail(id));
    }

    @Operation(summary = "周边推荐（瀑布流，一次性）")
    @GetMapping("/nearby")
    public Result<List<NearbyPoiVO>> nearby(@RequestParam(required = false) String city,
                                            @RequestParam(defaultValue = "20") int limit) {
        return Result.success(checkinService.nearby(city, limit));
    }

    @Operation(summary = "周边推荐 - 分页（无限滚使用）")
    @GetMapping("/nearby-page")
    public Result<PageResult<NearbyPoiVO>> nearbyPage(@RequestParam(required = false) String city,
                                                      @RequestParam(defaultValue = "1") long page,
                                                      @RequestParam(defaultValue = "10") long pageSize) {
        return Result.success(checkinService.nearbyPaged(city, page, pageSize));
    }

    @Operation(summary = "热门城市")
    @GetMapping("/hot-cities")
    public Result<List<HotCityVO>> hotCities(@RequestParam(defaultValue = "10") int limit) {
        return Result.success(checkinService.hotCities(limit));
    }

    @Operation(summary = "发布打卡")
    @PostMapping("/publish")
    public Result<Long> publish(@RequestBody @Valid CheckinPublishRequest req) {
        return Result.success(checkinService.publish(req));
    }

    @Operation(summary = "当前用户的所有打卡（分页）")
    @GetMapping("/my")
    public Result<PageResult<NearbyPoiVO>> my(@RequestParam(defaultValue = "1") long page,
                                              @RequestParam(defaultValue = "12") long pageSize) {
        return Result.success(checkinService.myCheckins(page, pageSize));
    }

    @Operation(summary = "当前用户统计：打卡 / 点赞 / 评论 / 城市数")
    @GetMapping("/my-stats")
    public Result<java.util.Map<String, Object>> myStats() {
        return Result.success(checkinService.myStats());
    }

    @Operation(summary = "搜索打卡（用于地图跳转）")
    @GetMapping("/search")
    public Result<List<MapMarkerVO>> search(@RequestParam String keyword,
                                            @RequestParam(defaultValue = "20") int limit) {
        return Result.success(checkinService.search(keyword, limit));
    }
}
