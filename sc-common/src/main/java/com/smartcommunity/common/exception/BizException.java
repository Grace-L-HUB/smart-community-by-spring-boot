package com.smartcommunity.common.exception;

import com.smartcommunity.common.api.ErrorCode;

/**
 * 业务异常：由业务代码主动抛出，由 {@link GlobalExceptionHandler} 统一转换为标准响应。
 */
public class BizException extends RuntimeException {

    private final int code;

    public BizException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.code = errorCode.getCode();
    }

    public BizException(ErrorCode errorCode, String message) {
        super(message);
        this.code = errorCode.getCode();
    }

    public int getCode() {
        return code;
    }

    public static BizException of(ErrorCode errorCode) {
        return new BizException(errorCode);
    }
}
