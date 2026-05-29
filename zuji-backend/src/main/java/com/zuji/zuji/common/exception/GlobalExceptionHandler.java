package com.zuji.zuji.common.exception;

import com.zuji.zuji.common.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * @Description:
 * @Author: HY
 * @Date 2026/5/23 23:35
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 捕获自定义的业务异常（保留 ResultCode 中定义的 code，不能统一套 500）
    @ExceptionHandler(BusinessException.class)
    public Result<?> handleBusinessException(BusinessException e) {
        log.error("业务异常: {}", e.getMessage());
        return Result.failed(e.getResultCode());
    }

    // 捕获系统未知异常
    @ExceptionHandler(Exception.class)
    public Result<?> handleException(Exception e) {
        log.error("系统未知异常: ", e);
        // 把异常类名和 message 暴露出来，方便定位（生产环境建议改回"系统开小差了"）
        String simple = e.getClass().getSimpleName();
        String msg = e.getMessage() == null ? "" : e.getMessage();
        return Result.failed(simple + ": " + msg);
    }
}
