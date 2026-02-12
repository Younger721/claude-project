package com.education.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * API网关服务 - Spring Cloud Gateway
 *
 * 教学要点：
 * 1. @EnableDiscoveryClient 启用服务发现客户端
 * 2. 统一入口点，所有外部请求都通过网关
 * 3. 路由、过滤、限流、熔断等功能演示
 * 4. 跨域处理、认证授权、监控等
 */
@SpringBootApplication
@EnableDiscoveryClient
public class GatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }

    /**
     * 启动说明：
     * 1. 确保Eureka服务已启动
     * 2. 启动网关服务
     * 3. 访问 http://localhost:8080 测试网关路由
     * 4. 通过网关访问各微服务：http://localhost:8080/api/users/1
     */
}