package com.zuji.zuji.modules.reservation.controller;

import com.zuji.zuji.common.result.Result;
import com.zuji.zuji.modules.reservation.dto.CreateReservationRequest;
import com.zuji.zuji.modules.reservation.service.ReservationService;
import com.zuji.zuji.modules.reservation.vo.ReservationVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "预约")
@RestController
@RequestMapping("/reservation")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;

    @Operation(summary = "创建预约（无需登录）")
    @PostMapping("/create")
    public Result<Void> create(@RequestBody @Valid CreateReservationRequest req) {
        reservationService.create(req);
        return Result.success(null);
    }

    @Operation(summary = "我的预约列表（需登录）")
    @GetMapping("/mine")
    public Result<List<ReservationVO>> mine() {
        return Result.success(reservationService.mine());
    }

    @Operation(summary = "取消预约")
    @PutMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        reservationService.cancel(id);
        return Result.success(null);
    }
}
