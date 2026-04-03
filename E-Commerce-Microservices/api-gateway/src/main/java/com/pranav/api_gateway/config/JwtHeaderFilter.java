package com.pranav.api_gateway.config;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;


@Component
public class JwtHeaderFilter implements GlobalFilter {

	@Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        String path = exchange.getRequest().getURI().getPath();

        // ✅ Skip auth endpoints
        if (path.startsWith("/api/auth")) {
            return chain.filter(exchange);
        }

        return ReactiveSecurityContextHolder.getContext()
                .map(securityContext -> securityContext.getAuthentication())
                .flatMap(authentication -> {

                    if (authentication == null || !(authentication.getPrincipal() instanceof Jwt jwt)) {
                        return chain.filter(exchange);
                    }

                    String userId = jwt.getClaimAsString("userId");
                    String role = jwt.getClaimAsString("role");

                    ServerWebExchange mutatedExchange = exchange.mutate()
                            .request(builder -> builder.headers(headers -> {
                                headers.add("X-User-Id", userId);
                                headers.add("X-User-Role", role);
                            }))
                            .build();

                    return chain.filter(mutatedExchange);
                })
                // 🔥 THIS LINE FIXES YOUR ISSUE
                .switchIfEmpty(chain.filter(exchange));
    }
}
