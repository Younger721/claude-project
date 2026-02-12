package com.education.user;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * 用户服务 - 微服务示例
 *
 * 教学要点：
 * 1. @EnableDiscoveryClient 启用服务注册发现
 * 2. 用户管理的基础CRUD操作
 * 3. JPA实体关系映射
 * 4. Redis缓存应用
 * 5. JWT认证授权
 * 6. 服务间通信示例
 */
@SpringBootApplication
@EnableDiscoveryClient
public class UserServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(UserServiceApplication.class, args);
    }

    /**
     * 服务启动说明：
     * 1. 确保MySQL和Redis已启动
     * 2. 确保Eureka已启动
     * 3. 启动用户服务
     * 4. 访问 http://localhost:8761 查看服务注册情况
     * 5. 测试API：GET http://localhost:8081/api/users
     */
}