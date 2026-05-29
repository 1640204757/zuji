package com.zuji.zuji.modules.admin.controller;

import com.zuji.zuji.common.result.Result;
import com.zuji.zuji.modules.reservation.service.ReservationService;
import com.zuji.zuji.modules.reservation.vo.AdminReservationVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "A4-预约管理")
@RestController
@RequestMapping("/admin/reservation")
@RequiredArgsConstructor
public class AdminReservationController {

    private final ReservationService reservationService;

    @Operation(summary = "预约列表（可按日期/状态筛选）")
    @GetMapping("/list")
    public Result<List<AdminReservationVO>> list(
            @RequestParam(required = false) String date,
            @RequestParam(required = false) Integer status) {
        return Result.success(reservationService.adminList(date, status));
    }

    @Operation(summary = "同意预约（待审核→已同意）")
    @PutMapping("/{id}/approve")
    public Result<Void> approve(@PathVariable Long id) {
        reservationService.approve(id);
        return Result.success(null);
    }

    @Operation(summary = "核销预约（已同意→已核销）")
    @PutMapping("/{id}/verify")
    public Result<Void> verify(@PathVariable Long id) {
        reservationService.verify(id);
        return Result.success(null);
    }
}
