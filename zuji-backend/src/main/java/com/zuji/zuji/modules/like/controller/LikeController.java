package com.zuji.zuji.modules.like.controller;

import com.zuji.zuji.common.result.Result;
import com.zuji.zuji.modules.like.service.LikeService;
import com.zuji.zuji.modules.like.vo.MyLikedVO;
import com.zuji.zuji.modules.like.vo.ReceivedLikeVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "03-点赞")
@RestController
@RequestMapping("/like")
@RequiredArgsConstructor
public class LikeController {

    private final LikeService likeService;

    /**
     * 点赞 / 取消点赞（切换）
     * 返回 true = 当前已点赞，false = 当前未点赞
     */
    @Operation(summary = "点赞/取消点赞")
    @PostMapping("/toggle")
    public Result<Boolean> toggle(@RequestParam Long checkinId) {
        return Result.success(likeService.toggle(checkinId));
    }

    /**
     * 查询当前用户是否已点赞该打卡
     */
    @Operation(summary = "查询是否已点赞")
    @GetMapping("/status")
    public Result<Boolean> status(@RequestParam Long checkinId) {
        return Result.success(likeService.isLiked(checkinId));
    }

    /**
     * 别人赞了我的打卡列表（最多 100 条）
     */
    @Operation(summary = "收到的点赞")
    @GetMapping("/received")
    public Result<List<ReceivedLikeVO>> received() {
        return Result.success(likeService.receivedLikes());
    }

    /**
     * 我点赞过的打卡（分页）
     */
    @Operation(summary = "我点赞的打卡")
    @GetMapping("/my-liked")
    public Result<List<MyLikedVO>> myLiked(@RequestParam(defaultValue = "1") int page) {
        return Result.success(likeService.myLiked(page));
    }
}
