package com.smartcommunity.common.exception;

import com.smartcommunity.common.api.ErrorCode;
import com.smartcommunity.common.api.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理：把异常转换为 {@code { code, message, data, traceId }} 统一响应。
 * <p>注意：本类通过 {@code WebCommonAutoConfiguration} 注册，仅在 Servlet（WebMVC）环境下生效。</p>
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BizException.class)
    public Result<Void> handleBizException(BizException ex) {
        log.warn("业务异常: code={}, message={}", ex.getCode(), ex.getMessage());
        return Result.fail(ex.getCode(), ex.getMessage());
    }

    /**
     * {@code MethodArgumentNotValidException} 在 Spring 6 中继承自 {@link BindException}，
     * 因此一个处理器即可覆盖 @RequestBody 校验失败与表单绑定失败。
     */
    @ExceptionHandler(BindException.class)
    public Result<Void> handleBindException(BindException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(this::formatFieldError)
                .orElse(ErrorCode.VALIDATION_FAILED.getMessage());
        log.warn("参数校验失败: {}", message);
        return Result.fail(ErrorCode.VALIDATION_FAILED, message);
    }

    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception ex) {
        log.error("系统未捕获异常", ex);
        return Result.fail(ErrorCode.SYSTEM_ERROR);
    }

    private String formatFieldError(FieldError fieldError) {
        return fieldError.getField() + " " + fieldError.getDefaultMessage();
    }
}
