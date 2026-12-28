package com.smartcommunity.gateway.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * 网关鉴权白名单配置，前缀 {@code sc.gateway.security}。
 */
@ConfigurationProperties(prefix = "sc.gateway.security")
public class GatewaySecurityProperties {

    /** 免鉴权路径，支持 Ant 风格通配符 */
    private List<String> whitelist = new ArrayList<>(List.of(
            "/api/v1/auth/login",
            "/api/v1/auth/wx-login",
            "/api/v1/auth/refresh",
            "/api/v1/auth/password-reset",
            "/actuator/**",
            "/ws/**"
    ));

    public List<String> getWhitelist() {
        return whitelist;
    }

    public void setWhitelist(List<String> whitelist) {
        this.whitelist = whitelist;
    }
}
