package com.zuji.zuji.modules.admin.dto;

import lombok.Data;

@Data
public class RejectRequest {
    /** 拒绝原因（可选） */
    private String reason;
}
