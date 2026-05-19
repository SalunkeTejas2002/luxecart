package com.luxecart.gateway.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class LoggingGlobalFilter implements GlobalFilter, Ordered {

    private static final Logger log = LoggerFactory.getLogger(LoggingGlobalFilter.class);

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        long startTime = System.currentTimeMillis();
        String correlationId = request.getHeaders().getFirst(CorrelationIdGlobalFilter.CORRELATION_ID_HEADER);

        log.info("Gateway inbound method={} path={} correlationId={}",
                request.getMethod(),
                request.getURI().getPath(),
                correlationId);

        return chain.filter(exchange)
                .doOnSuccess(done -> log.info(
                        "Gateway outbound method={} path={} status={} durationMs={} correlationId={}",
                        request.getMethod(),
                        request.getURI().getPath(),
                        exchange.getResponse().getStatusCode() != null
                                ? exchange.getResponse().getStatusCode().value()
                                : 0,
                        System.currentTimeMillis() - startTime,
                        correlationId))
                .doOnError(error -> log.error(
                        "Gateway error method={} path={} correlationId={} message={}",
                        request.getMethod(),
                        request.getURI().getPath(),
                        correlationId,
                        error.getMessage()));
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 1;
    }
}
