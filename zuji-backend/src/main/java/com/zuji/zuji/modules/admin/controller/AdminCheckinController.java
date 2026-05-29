package com.zuji.zuji.modules.admin.controller;

import com.zuji.zuji.common.page.PageResult;
import com.zuji.zuji.common.result.Result;
import com.zuji.zuji.modules.admin.dto.RejectRequest;
import com.zuji.zuji.modules.admin.service.AdminCheckinService;
import com.zuji.zuji.modules.admin.vo.AdminCheckinVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

@Tag(name = "A2-打卡审核")
@RestController
@RequestMapping("/admin/checkin")
@RequiredArgsConstructor
public class AdminCheckinController {

    private final AdminCheckinService adminCheckinService;
    private final RedisTemplate<String, Object> redis;

    @Operation(summary = "打卡列表（分页，支持按状态/关键词筛选）")
    @GetMapping("/list")
    public Result<PageResult<AdminCheckinVO>> list(
            @RequestParam(required = false) Byte auditStatus,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1")  long page,
            @RequestParam(defaultValue = "20") long pageSize) {
        return Result.success(adminCheckinService.list(auditStatus, keyword, page, pageSize));
    }

    @Operation(summary = "打卡详情（管理员预览完整内容）")
    @GetMapping("/{id}/detail")
    public Result<AdminCheckinVO> detail(@PathVariable Long id) {
        return Result.success(adminCheckinService.detail(id));
    }

    @Operation(summary = "待审核列表（快捷入口）")
    @GetMapping("/pending")
    public Result<PageResult<AdminCheckinVO>> pending(
            @RequestParam(defaultValue = "1")  long page,
            @RequestParam(defaultValue = "20") long pageSize) {
        return Result.success(adminCheckinService.pending(page, pageSize));
    }

    @Operation(summary = "通过审核")
    @PutMapping("/{id}/approve")
    public Result<Void> approve(@PathVariable Long id) {
        adminCheckinService.approve(id);
        return Result.success(null);
    }

    @Operation(summary = "拒绝审核")
    @PutMapping("/{id}/reject")
    public Result<Void> reject(@PathVariable Long id,
                               @RequestBody(required = false) RejectRequest req) {
        String reason = req != null ? req.getReason() : null;
        adminCheckinService.reject(id, reason);
        return Result.success(null);
    }

    @Operation(summary = "下架（强制隐藏已通过的打卡）")
    @PutMapping("/{id}/take-down")
    public Result<Void> takeDown(@PathVariable Long id) {
        adminCheckinService.takeDown(id);
        return Result.success(null);
    }

    @Operation(summary = "强制删除（物理删除，慎用）")
    @DeleteMapping("/{id}")
    public Result<Void> forceDelete(@PathVariable Long id) {
        adminCheckinService.forceDelete(id);
        return Result.success(null);
    }

    @Operation(summary = "清除地图/附近缓存（审核通过后若地图未刷新时使用）")
    @PostMapping("/flush-map-cache")
    public Result<Void> flushMapCache() {
        // 清地图 marker 缓存
        var mapKeys = redis.keys("checkin:map:*");
        if (mapKeys != null && !mapKeys.isEmpty()) redis.delete(mapKeys);
        // 清附近列表缓存
        var nearbyKeys = redis.keys("checkin:nearby:*");
        if (nearbyKeys != null && !nearbyKeys.isEmpty()) redis.delete(nearbyKeys);
        return Result.success(null);
    }
}
