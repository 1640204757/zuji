package com.zuji.zuji.common.exception;

import com.zuji.zuji.common.result.ResultCode;
import lombok.Getter;

/**
 * @Description:
 * @Author: HY
 * @Date 2026/5/23 23:35
 */
@Getter
public class BusinessException extends RuntimeException {
    private final ResultCode resultCode;

    public BusinessException(ResultCode resultCode) {
        super(resultCode.getMessage());
        this.resultCode = resultCode;
    }

    public BusinessException(String message) {
        super(message);
        this.resultCode = ResultCode.BUSINESS_ERROR;
    }
}
