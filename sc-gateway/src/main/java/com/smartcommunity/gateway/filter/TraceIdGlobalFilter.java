package com.smartcommunity.gateway.filter;

import com.smartcommunity.common.constant.HeaderConstants;
import org.slf4j.MDC;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * 网关链路追踪：为每个请求生成 traceId 并向下游透传，响应头同步返回。
 */
@Component
public class TraceIdGlobalFilter implements GlobalFilter, Ordered {

    public static final String TRACE_ID_MDC_KEY = "traceId";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String traceId = exchange.getRequest().getHeaders().getFirst(HeaderConstants.TRACE_ID);
        if (!StringUtils.hasText(traceId)) {
            traceId = UUID.randomUUID().toString().replace("-", "");
        }
        final String finalTraceId = traceId;

        ServerHttpRequest request = exchange.getRequest().mutate()
                .header(HeaderConstants.TRACE_ID, finalTraceId)
                .build();

        exchange.getResponse().getHeaders().set(HeaderConstants.TRACE_ID, finalTraceId);

        MDC.put(TRACE_ID_MDC_KEY, finalTraceId);
        return chain.filter(exchange.mutate().request(request).build())
                .doFinally(signal -> MDC.remove(TRACE_ID_MDC_KEY));
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 10;
    }
}
