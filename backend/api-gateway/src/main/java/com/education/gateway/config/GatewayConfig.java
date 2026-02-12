package com.education.gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpMethod;

/**
 * 网关路由配置类
 *
 * 教学要点：
 * 1. 路由断言工厂 (Path, Method, Header等)
 * 2. 过滤器链 (AddRequestHeader, CircuitBreaker, Retry等)
 * 3. 负载均衡 (lb://服务名)
 * 4. 熔断降级 (CircuitBreaker)
 * 5. 限流 (RateLimiter)
 */
@Configuration
public class GatewayConfig {

    /**
     * 路由配置
     * 演示多种路由策略和过滤器使用
     */
    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                // 用户服务路由
                .route("user-service", r -> r.path("/api/users/**")
                        .filters(f -> f
                                .stripPrefix(2)  // 去掉/api前缀
                                .addRequestHeader("X-Gateway", "Spring-Cloud-Gateway")
                                .circuitBreaker(config -> config
                                        .setName("user-service")
                                        .setFallbackUri("forward:/fallback/user"))
                                .retry(config -> config
                                        .setRetries(3)
                                        .setBackoff(java.time.Duration.ofMillis(100),
                                                  java.time.Duration.ofMillis(1000),
                                                  2, true))
                                .requestRateLimiter(config -> config
                                        .setRateLimiter(redisRateLimiter())
                                        .setKeyResolver(exchange ->
                                            reactor.core.publisher.Mono.just(
                                                exchange.getRequest().getRemoteAddress().getAddress().getHostAddress()
                                            )
                                        )
                                )
                        )
                        .uri("lb://user-service"))

                // 商品服务路由
                .route("product-service", r -> r.path("/api/products/**")
                        .filters(f -> f
                                .stripPrefix(2)
                                .addRequestHeader("X-Gateway", "Spring-Cloud-Gateway")
                                .circuitBreaker(config -> config
                                        .setName("product-service")
                                        .setFallbackUri("forward:/fallback/product"))
                        )
                        .uri("lb://product-service"))

                // 订单服务路由
                .route("order-service", r -> r.path("/api/orders/**")
                        .filters(f -> f
                                .stripPrefix(2)
                                .addRequestHeader("X-Gateway", "Spring-Cloud-Gateway")
                                .circuitBreaker(config -> config
                                        .setName("order-service")
                                        .setFallbackUri("forward:/fallback/order"))
                        )
                        .uri("lb://order-service"))

                // 支付服务路由
                .route("payment-service", r -> r.path("/api/payments/**")
                        .filters(f -> f
                                .stripPrefix(2)
                                .circuitBreaker(config -> config
                                        .setName("payment-service")
                                        .setFallbackUri("forward:/fallback/payment"))
                        )
                        .uri("lb://payment-service"))

                // 通知服务路由
                .route("notification-service", r -> r.path("/api/notifications/**")
                        .filters(f -> f
                                .stripPrefix(2)
                                .circuitBreaker(config -> config
                                        .setName("notification-service")
                                        .setFallbackUri("forward:/fallback/notification"))
                        )
                        .uri("lb://notification-service"))

                // WebSocket路由（用于实时通知）
                .route("websocket-notifications", r -> r.path("/ws/notifications/**")
                        .uri("lb:ws://notification-service"))

                // 前端静态资源路由
                .route("frontend", r -> r.path("/")
                        .or().path("/static/**")
                        .or().path("/*.js")
                        .or().path("/*.css")
                        .or().path("/*.ico")
                        .uri("http://frontend:80"))

                .build();
    }

    /**
     * Redis限流器配置
     * 演示如何使用Redis进行请求限流
     */
    @Bean
    public org.springframework.cloud.gateway.filter.ratelimit.RedisRateLimiter redisRateLimiter() {
        return new org.springframework.cloud.gateway.filter.ratelimit.RedisRateLimiter(10, 20, 1);
    }

    /**
     * 全局过滤器配置
     * 演示全局跨域、认证等处理
     */
    @Bean
    public org.springframework.web.cors.reactive.CorsWebFilter corsWebFilter() {
        org.springframework.web.cors.CorsConfiguration corsConfig = new org.springframework.web.cors.CorsConfiguration();
        corsConfig.setAllowCredentials(true);
        corsConfig.addAllowedOrigin("*");
        corsConfig.addAllowedHeader("*");
        corsConfig.addAllowedMethod("*");

        org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource source =
                new org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", corsConfig);

        return new org.springframework.web.cors.reactive.CorsWebFilter(source);
    }
}