package com.zuji.zuji.modules.favorite.controller;

import com.zuji.zuji.common.result.Result;
import com.zuji.zuji.modules.checkin.entity.Checkin;
import com.zuji.zuji.modules.favorite.service.FavoriteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "收藏")
@RestController
@RequestMapping("/favorite")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService favoriteService;

    @Operation(summary = "收藏/取消收藏，返回当前是否已收藏")
    @PostMapping("/toggle")
    public Result<Boolean> toggle(@RequestParam Long checkinId) {
        return Result.success(favoriteService.toggle(checkinId));
    }

    @Operation(summary = "我收藏的打卡列表")
    @GetMapping("/my")
    public Result<List<Checkin>> myFavorites(
            @RequestParam(defaultValue = "1") int page) {
        return Result.success(favoriteService.myFavorites(page));
    }
}
