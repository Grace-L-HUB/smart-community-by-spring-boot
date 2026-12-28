package com.smartcommunity.common.security;

import com.smartcommunity.common.constant.ClientTypes;

/**
 * 当前请求的用户上下文，由网关解析 JWT 后透传的请求头填充。
 *
 * @param userId     用户 ID
 * @param role       角色编码（resident / property / admin）
 * @param clientType 客户端类型（web / miniapp）
 */
public record UserContext(Long userId, String role, String clientType) {

    public boolean isMiniapp() {
        return ClientTypes.MINIAPP.equals(clientType);
    }

    public boolean isWeb() {
        return ClientTypes.WEB.equals(clientType);
    }
}
