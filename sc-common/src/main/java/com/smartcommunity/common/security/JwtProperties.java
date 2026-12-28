package com.smartcommunity.common.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * JWT 相关配置，前缀 {@code sc.jwt}。
 */
@ConfigurationProperties(prefix = "sc.jwt")
public class JwtProperties {

    /** 签名密钥，HS256 要求不少于 32 字节，生产环境务必通过环境变量注入 */
    private String secret = "smart-community-jwt-secret-change-me-in-production-2027";

    /** 访问令牌有效期 */
    private Duration accessTokenTtl = Duration.ofHours(2);

    /** 刷新令牌有效期 */
    private Duration refreshTokenTtl = Duration.ofDays(7);

    /** 签发者 */
    private String issuer = "smart-community";

    public String getSecret() {
        return secret;
    }

    public void setSecret(String secret) {
        this.secret = secret;
    }

    public Duration getAccessTokenTtl() {
        return accessTokenTtl;
    }

    public void setAccessTokenTtl(Duration accessTokenTtl) {
        this.accessTokenTtl = accessTokenTtl;
    }

    public Duration getRefreshTokenTtl() {
        return refreshTokenTtl;
    }

    public void setRefreshTokenTtl(Duration refreshTokenTtl) {
        this.refreshTokenTtl = refreshTokenTtl;
    }

    public String getIssuer() {
        return issuer;
    }

    public void setIssuer(String issuer) {
        this.issuer = issuer;
    }
}
