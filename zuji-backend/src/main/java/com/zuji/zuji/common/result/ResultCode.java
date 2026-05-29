package com.zuji.zuji.common.result;

import lombok.Getter;

/**
 * @Description:
 * @Author: HY
 * @Date 2026/5/23 23:32
 */
@Getter
public enum ResultCode {
    SUCCESS(200, "操作成功"),
    VALIDATE_FAILED(404, "参数检验失败"),
    UNAUTHORIZED(401, "暂未登录或token已经过期"),
    FORBIDDEN(403, "没有相关权限"),
    FAILED(500, "操作失败"),
    BUSINESS_ERROR(1001, "业务执行异常");

    private final long code;
    private final String message;

    ResultCode(long code, String message) {
        this.code = code;
        this.message = message;
    }
}
