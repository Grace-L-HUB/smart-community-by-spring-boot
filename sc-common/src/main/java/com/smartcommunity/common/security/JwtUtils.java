package com.smartcommunity.common.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

/**
 * JWT 签发与解析工具，Web 端与小程序端共用同一套令牌格式。
 * <p>载荷包含 userId、role、clientType，网关统一校验并向下游透传用户上下文。</p>
 */
public class JwtUtils {

    public static final String CLAIM_USER_ID = "userId";
    public static final String CLAIM_ROLE = "role";
    public static final String CLAIM_CLIENT_TYPE = "clientType";
    public static final String CLAIM_TOKEN_TYPE = "tokenType";
    public static final String TOKEN_TYPE_ACCESS = "access";
    public static final String TOKEN_TYPE_REFRESH = "refresh";

    private final SecretKey signingKey;
    private final Duration accessTokenTtl;
    private final Duration refreshTokenTtl;
    private final String issuer;

    public JwtUtils(JwtProperties properties) {
        this.signingKey = Keys.hmacShaKeyFor(properties.getSecret().getBytes(StandardCharsets.UTF_8));
        this.accessTokenTtl = properties.getAccessTokenTtl();
        this.refreshTokenTtl = properties.getRefreshTokenTtl();
        this.issuer = properties.getIssuer();
    }

    public String createAccessToken(Long userId, String role, String clientType) {
        return createToken(userId, role, clientType, TOKEN_TYPE_ACCESS, accessTokenTtl);
    }

    public String createRefreshToken(Long userId, String role, String clientType) {
        return createToken(userId, role, clientType, TOKEN_TYPE_REFRESH, refreshTokenTtl);
    }

    /**
     * 解析并校验令牌，失败时抛出 {@link JwtException} 的子类（如 ExpiredJwtException）。
     */
    public Claims parse(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .requireIssuer(issuer)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean isRefreshToken(Claims claims) {
        return TOKEN_TYPE_REFRESH.equals(claims.get(CLAIM_TOKEN_TYPE, String.class));
    }

    public Long getUserId(Claims claims) {
        Number value = claims.get(CLAIM_USER_ID, Number.class);
        return value == null ? null : value.longValue();
    }

    public String getRole(Claims claims) {
        return claims.get(CLAIM_ROLE, String.class);
    }

    public String getClientType(Claims claims) {
        return claims.get(CLAIM_CLIENT_TYPE, String.class);
    }

    public long getAccessTokenTtlSeconds() {
        return accessTokenTtl.toSeconds();
    }

    private String createToken(Long userId, String role, String clientType, String tokenType, Duration ttl) {
        Instant now = Instant.now();
        return Jwts.builder()
                .issuer(issuer)
                .subject(String.valueOf(userId))
                .claim(CLAIM_USER_ID, userId)
                .claim(CLAIM_ROLE, role)
                .claim(CLAIM_CLIENT_TYPE, clientType)
                .claim(CLAIM_TOKEN_TYPE, tokenType)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(ttl)))
                .signWith(signingKey)
                .compact();
    }
}
