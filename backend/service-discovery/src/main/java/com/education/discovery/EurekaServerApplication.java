package com.education.discovery;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

/**
 * 服务注册中心 - Eureka Server
 *
 * 教学要点：
 * 1. @EnableEurekaServer 注解启用Eureka服务端
 * 2. 服务注册与发现原理
 * 3. 高可用配置（可扩展为集群模式）
 * 4. 健康检查机制
 */
@SpringBootApplication
@EnableEurekaServer
public class EurekaServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(EurekaServerApplication.class, args);
    }

    /**
     * 启动说明：
     * 1. 先启动服务注册中心
     * 2. 观察控制台日志：注册表初始化
     * 3. 访问 http://localhost:8761 查看Eureka控制台
     * 4. 启动其他微服务，观察服务注册过程
     */
}