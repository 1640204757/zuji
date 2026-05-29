package com.zuji.zuji.modules.admin.controller;

import com.zuji.zuji.common.page.PageResult;
import com.zuji.zuji.common.result.Result;
import com.zuji.zuji.modules.admin.service.AdminCommentService;
import com.zuji.zuji.modules.admin.vo.AdminCommentVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "A3-评论管理")
@RestController
@RequestMapping("/admin/comment")
@RequiredArgsConstructor
public class AdminCommentController {

    private final AdminCommentService adminCommentService;

    @Operation(summary = "评论列表（分页，支持按打卡/关键词筛选）")
    @GetMapping("/list")
    public Result<PageResult<AdminCommentVO>> list(
            @RequestParam(required = false) Long checkinId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1")  long page,
            @RequestParam(defaultValue = "20") long pageSize) {
        return Result.success(adminCommentService.list(checkinId, keyword, page, pageSize));
    }

    @Operation(summary = "删除单条评论")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        adminCommentService.delete(id);
        return Result.success(null);
    }

    @Operation(summary = "批量删除评论")
    @DeleteMapping("/batch")
    public Result<Void> batchDelete(@RequestBody List<Long> ids) {
        adminCommentService.batchDelete(ids);
        return Result.success(null);
    }
}
