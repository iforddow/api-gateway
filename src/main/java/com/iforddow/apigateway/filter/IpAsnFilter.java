package com.iforddow.apigateway.filter;

import org.jspecify.annotations.NonNull;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.net.InetSocketAddress;

public class IpAsnFilter implements GlobalFilter, Ordered {

    @Override
    public @NonNull Mono<Void> filter(@NonNull ServerWebExchange exchange, @NonNull GatewayFilterChain chain) {
        String clientIp = extractClientIp(exchange);

        if (isIpBlocked(clientIp) || isAsnBlocked(clientIp)) {
            exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
            return exchange.getResponse().setComplete();
        }

        return chain.filter(exchange);
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 2;
    }

    public String extractClientIp(ServerWebExchange exchange) {

        String xff = exchange.getRequest().getHeaders().getFirst("X-Forwarded-For");

        if(xff != null && !xff.isBlank()) {
            return xff.split(",")[0].trim();
        } else {

            InetSocketAddress remoteAddress = exchange.getRequest().getRemoteAddress();

            if(remoteAddress != null && remoteAddress.getAddress() != null) {
                return remoteAddress.getAddress().getHostAddress();
            }

            return null;
        }

    }

}
