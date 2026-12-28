package com.smartcommunity.gateway.filter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartcommunity.common.api.ErrorCode;
import com.smartcommunity.common.api.Result;
import com.smartcommunity.common.constant.HeaderConstants;
import com.smartcommunity.common.security.JwtUtils;
import com.smartcommunity.gateway.config.GatewaySecurityProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;

/**
 * 网关统一鉴权：解析 JWT → 校验令牌类型 → 将 userId / role / clientType 透传给下游服务。
 * <p>白名单路径直接放行，令牌非法时返回统一 401 响应。</p>
 */
@Component
public class JwtAuthGlobalFilter implements GlobalFilter, Ordered {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthGlobalFilter.class);

    private final JwtUtils jwtUtils;
    private final GatewaySecurityProperties securityProperties;
    private final ObjectMapper objectMapper;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    public JwtAuthGlobalFilter(JwtUtils jwtUtils,
                               GatewaySecurityProperties securityProperties,
                               ObjectMapper objectMapper) {
        this.jwtUtils = jwtUtils;
        this.securityProperties = securityProperties;
        this.objectMapper = objectMapper;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();
        if (isWhitelisted(path)) {
            return chain.filter(exchange);
        }

        String token = resolveToken(exchange.getRequest());
        if (!StringUtils.hasText(token)) {
            return writeUnauthorized(exchange, ErrorCode.UNAUTHORIZED);
        }

        Claims claims;
        try {
            claims = jwtUtils.parse(token);
        } catch (ExpiredJwtException ex) {
            return writeUnauthorized(exchange, ErrorCode.TOKEN_EXPIRED);
        } catch (JwtException | IllegalArgumentException ex) {
            log.warn("JWT 校验失败: path={}, reason={}", path, ex.getMessage());
            return writeUnauthorized(exchange, ErrorCode.TOKEN_INVALID);
        }

        if (jwtUtils.isRefreshToken(claims)) {
            // 刷新令牌不允许直接访问业务接口
            return writeUnauthorized(exchange, ErrorCode.TOKEN_INVALID);
        }

        ServerHttpRequest request = exchange.getRequest().mutate()
                .header(HeaderConstants.USER_ID, String.valueOf(jwtUtils.getUserId(claims)))
                .header(HeaderConstants.USER_ROLE, nullSafe(jwtUtils.getRole(claims)))
                .header(HeaderConstants.CLIENT_TYPE, nullSafe(jwtUtils.getClientType(claims)))
                .build();
        return chain.filter(exchange.mutate().request(request).build());
    }

    private boolean isWhitelisted(String path) {
        return securityProperties.getWhitelist().stream()
                .anyMatch(pattern -> pathMatcher.match(pattern, path));
    }

    private String resolveToken(ServerHttpRequest request) {
        String header = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (StringUtils.hasText(header) && header.startsWith(HeaderConstants.BEARER_PREFIX)) {
            return header.substring(HeaderConstants.BEARER_PREFIX.length()).trim();
        }
        // 小程序 WebSocket 等场景允许通过查询参数传递令牌
        return request.getQueryParams().getFirst("token");
    }

    private String nullSafe(String value) {
        return value == null ? "" : value;
    }

    private Mono<Void> writeUnauthorized(ServerWebExchange exchange, ErrorCode errorCode) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        byte[] body;
        try {
            body = objectMapper.writeValueAsBytes(Result.fail(errorCode));
        } catch (JsonProcessingException ex) {
            log.error("序列化鉴权失败响应异常", ex);
            body = ("{\"code\":" + errorCode.getCode() + ",\"message\":\"" + errorCode.getMessage() + "\"}")
                    .getBytes(StandardCharsets.UTF_8);
        }
        DataBuffer buffer = response.bufferFactory().wrap(body);
        return response.writeWith(Mono.just(buffer));
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 20;
    }
}
