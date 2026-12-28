package com.smartcommunity.common.constant;

/**
 * 客户端类型标识，写入 JWT 的 clientType 载荷，用于多端统一认证。
 */
public final class ClientTypes {

    public static final String WEB = "web";
    public static final String MINIAPP = "miniapp";

    private ClientTypes() {
    }
}
