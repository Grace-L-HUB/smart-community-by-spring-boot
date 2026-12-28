package com.smartcommunity.common.api;

/**
 * 统一错误码。分段规则：
 * <ul>
 *     <li>0：成功</li>
 *     <li>1xxx：认证与授权</li>
 *     <li>2xxx：业务校验</li>
 *     <li>3xxx：系统与基础设施</li>
 * </ul>
 */
public enum ErrorCode {

    SUCCESS(0, "success"),

    UNAUTHORIZED(1001, "未认证或登录已过期"),
    TOKEN_INVALID(1002, "Token 无效"),
    TOKEN_EXPIRED(1003, "Token 已过期"),
    FORBIDDEN(1004, "无访问权限"),
    LOGIN_FAILED(1005, "账号或密码错误"),
    ACCOUNT_DISABLED(1006, "账号已被禁用"),
    TOKEN_BLACKLISTED(1007, "Token 已失效，请重新登录"),

    BAD_REQUEST(2001, "请求参数不合法"),
    VALIDATION_FAILED(2002, "参数校验失败"),
    DATA_NOT_FOUND(2003, "数据不存在"),
    STATE_CONFLICT(2004, "当前状态不允许该操作"),
    DATA_DUPLICATED(2005, "数据已存在"),
    BUSINESS_RULE_VIOLATED(2006, "业务规则校验未通过"),
    AI_DEGRADED(2101, "AI 服务不可用，已降级为规则判定"),

    SYSTEM_ERROR(3001, "系统内部错误"),
    SERVICE_UNAVAILABLE(3002, "依赖服务不可用"),
    RATE_LIMITED(3003, "请求过于频繁，请稍后重试"),
    REMOTE_CALL_FAILED(3004, "远程调用失败");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
