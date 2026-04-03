package com.pranav.api_gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApiGatewayConfiguration {

	@Bean
	public RouteLocator gatewayRouter(RouteLocatorBuilder builder) {
		return builder.routes()
				.route(p -> p.path("/api/user/**").uri("lb://auth-service"))
				.route(p -> p.path("/api/auth/**").uri("lb://auth-service"))
				.route(p -> p.path("/api/products/**").uri("lb://product-category-service"))
				.route(p -> p.path("/api/categories/**").uri("lb://product-category-service"))
				.route(p -> p.path("/api/cart/**").uri("lb://cart-service"))
				.route(p -> p.path("/api/coupons/**").uri("lb://coupon-service"))
				.route(p -> p.path("/api/notifications/**").uri("lb://notification-service"))
				.build();
		
	}
}
