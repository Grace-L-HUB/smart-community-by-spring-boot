package com.smartcommunity.common.constant;

/**
 * 网关与下游服务之间透传用户上下文所使用的请求头。
 */
public final class HeaderConstants {

    /** 认证头 */
    public static final String AUTHORIZATION = "Authorization";
    /** 认证头前缀 */
    public static final String BEARER_PREFIX = "Bearer ";
    /** 链路追踪 ID */
    public static final String TRACE_ID = "X-Trace-Id";
    /** 网关校验 JWT 后透传的用户 ID */
    public static final String USER_ID = "X-User-Id";
    /** 网关校验 JWT 后透传的角色编码 */
    public static final String USER_ROLE = "X-User-Role";
    /** 网关校验 JWT 后透传的客户端类型 */
    public static final String CLIENT_TYPE = "X-Client-Type";

    private HeaderConstants() {
    }
}
