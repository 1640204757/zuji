package com.zuji.zuji.modules.comment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CommentPublishRequest {
    @NotNull(message = "checkinId不能为空")
    private Long checkinId;

    @NotBlank(message = "评论内容不能为空")
    private String content;
}
