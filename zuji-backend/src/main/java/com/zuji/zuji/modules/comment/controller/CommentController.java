package com.zuji.zuji.modules.comment.controller;

import com.zuji.zuji.common.result.Result;
import com.zuji.zuji.modules.comment.dto.CommentPublishRequest;
import com.zuji.zuji.modules.comment.service.CommentService;
import com.zuji.zuji.modules.comment.vo.CommentReceivedVO;
import com.zuji.zuji.modules.comment.vo.CommentVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "03-评论")
@RestController
@RequestMapping("/comment")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @Operation(summary = "收到的评论（别人评论了我的打卡，最多100条）")
    @GetMapping("/received")
    public Result<List<CommentReceivedVO>> received() {
        return Result.success(commentService.received());
    }

    @Operation(summary = "获取打卡评论列表")
    @GetMapping("/list")
    public Result<List<CommentVO>> list(@RequestParam Long checkinId) {
        return Result.success(commentService.list(checkinId));
    }

    @Operation(summary = "发布评论")
    @PostMapping("/publish")
    public Result<Void> publish(@RequestBody @Valid CommentPublishRequest req) {
        commentService.publish(req);
        return Result.success(null);
    }
}
