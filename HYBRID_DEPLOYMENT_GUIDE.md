# Spring Cloud Vue Demo 混合部署模式完整指南

## 📋 项目概述

本指南详细介绍如何在虚拟机Docker环境中采用混合部署模式运行Spring Cloud微服务项目。该模式充分利用虚拟机的稳定性和本地开发的便捷性，提供最优的开发体验。

## 🏗️ 部署架构设计

### 网络拓扑结构

```
┌─────────────────宿主机─────────────────┐
│  ┌─────────────┐  ┌─────────────────┐  │
│  │  IDE开发环境  │  │  浏览器前端访问  │  │
│  │ (本地运行)    │  │ (localhost:5173)│  │
│  └─────────────┘  └─────────────────┘  │
│           │                 │            │
│           ▼                 ▼            │
│  ┌─────────────────────────────────┐    │
│  │    本地网络通信 (localhost)      │    │
│  └─────────────────────────────────┘    │
└──────────────────────────────────────────┘
                    │
                    ▼
┌──────────────虚拟机 (192.168.56.101)─────────────┐
│  ┌─────────────────────────────────────────────┐  │
│  │           Docker Bridge Network              │  │
│  │  ┌─────────┐ ┌─────────┐ ┌─────────┐       │  │
│  │  │  MySQL  │ │  Redis  │ │  Kafka  │       │  │
│  │  │ :3306   │ │ :6379   │ │ :9092   │       │  │
│  │  └─────────┘ └─────────┘ └─────────┘       │  │
│  │                                             │  │
│  │  ┌─────────┐ ┌─────────┐ ┌─────────┐       │  │
│  │  │RabbitMQ │ │ Seata   │ │ Zookeep.│       │  │
│  │  │ :5672   │ │ :8091   │ │ :2181   │       │  │
│  │  └─────────┘ └─────────┘ └─────────┘       │  │
│  └─────────────────────────────────────────────┘  │
└────────────────────────────────────────────────────┘
```

### 服务部署策略

| 服务类别 | 部署位置 | 端口映射 | 说明 |
|---------|---------|---------|------|
| 数据库服务 | 虚拟机Docker | 3306:3306 | MySQL主数据库 |
| 缓存服务 | 虚拟机Docker | 6379:6379 | Redis缓存 |
| 消息队列 | 虚拟机Docker | 9092:9092 | Kafka消息中间件 |
| 消息队列 | 虚拟机Docker | 5672:5672 | RabbitMQ任务队列 |
| 注册中心 | 本地IDE | 8761 | Eureka服务发现 |
| API网关 | 本地IDE | 8080 | Spring Cloud Gateway |
| 业务服务 | 本地IDE | 8081+ | 各微服务实例 |
| 前端应用 | 本地Node.js | 5173 | Vue 3开发服务器 |

## 🛠️ 环境准备与配置

### 虚拟机环境要求

#### 硬件配置标准
```bash
# 推荐配置规格
CPU: 4核心 (Intel i5 8代以上或AMD Ryzen 5)
内存: 8GB RAM (最低6GB)
存储: 50GB SSD可用空间
网络: VirtualBox Host-Only或VMware NAT模式
```

#### 软件环境安装
```bash
# Ubuntu 20.04 LTS 系统安装步骤
# 1. 更新系统包
sudo apt update && sudo apt upgrade -y

# 2. 安装Docker引擎
sudo apt install docker.io -y
sudo systemctl start docker
sudo systemctl enable docker

# 3. 安装Docker Compose
sudo curl -L "https://github.com/docker/compose/releases/download/v2.20.0/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose
sudo chmod +x /usr/local/bin/docker-compose

# 4. 验证安装
docker --version
docker-compose --version
```

#### 网络配置设置
```bash
# 配置VirtualBox Host-Only网络
# 虚拟机网络适配器设置:
# 网卡1: NAT (访问外网)
# 网卡2: Host-Only (与宿主机通信)

# 查看网络配置
ip addr show
# 应显示类似: inet 192.168.56.101/24
```

### 宿主机开发环境

#### 必需软件清单
```bash
# Java开发环境
Java JDK 17+ (Oracle JDK或OpenJDK)
Apache Maven 3.8+
Git 2.25+

# 前端开发环境
Node.js 18+ LTS版本
npm 8+ 或 yarn 1.22+

# 开发工具
IntelliJ IDEA Ultimate (推荐)
Visual Studio Code (备选)
Postman API测试工具
```

#### 环境变量配置
```bash
# ~/.bashrc 或 ~/.zshrc 添加以下内容
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk
export MAVEN_HOME=/opt/apache-maven-3.9.0
export PATH=$PATH:$JAVA_HOME/bin:$MAVEN_HOME/bin

# 重新加载配置
source ~/.bashrc
```

## 🔧 详细部署实施步骤

### 第一阶段：虚拟机基础设施部署

#### 1.1 项目代码准备
```bash
# 在虚拟机中克隆项目
git clone https://github.com/your-username/spring-cloud-vue-demo.git
cd spring-cloud-vue-demo

# 设置执行权限
chmod +x start-demo.sh
chmod +x HYBRID_STARTUP.sh
```

#### 1.2 Docker Compose配置调整
```yaml
# docker-compose-hybrid.yml (新建文件)
version: '3.8'

services:
  mysql:
    image: mysql:8.0
    container_name: mysql-hybrid
    environment:
      MYSQL_ROOT_PASSWORD: root123
      MYSQL_DATABASE: spring_cloud_demo
      MYSQL_USER: demo
      MYSQL_PASSWORD: demo123
    ports:
      - "3306:3306"  # 映射到虚拟机端口
    volumes:
      - mysql_data_hybrid:/var/lib/mysql
      - ./infrastructure/mysql/init:/docker-entrypoint-initdb.d
    networks:
      - hybrid_network
    restart: unless-stopped

  redis:
    image: redis:7-alpine
    container_name: redis-hybrid
    ports:
      - "6379:6379"  # Redis端口映射
    volumes:
      - redis_data_hybrid:/data
    networks:
      - hybrid_network
    restart: unless-stopped

  zookeeper:
    image: confluentinc/cp-zookeeper:7.4.0
    container_name: zookeeper-hybrid
    environment:
      ZOOKEEPER_CLIENT_PORT: 2181
      ZOOKEEPER_TICK_TIME: 2000
    ports:
      - "2181:2181"
    networks:
      - hybrid_network

  kafka:
    image: confluentinc/cp-kafka:7.4.0
    container_name: kafka-hybrid
    depends_on:
      - zookeeper
    ports:
      - "9092:9092"
    environment:
      KAFKA_BROKER_ID: 1
      KAFKA_ZOOKEEPER_CONNECT: zookeeper:2181
      KAFKA_ADVERTISED_LISTENERS: PLAINTEXT://192.168.56.101:9092
      KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR: 1
    networks:
      - hybrid_network

networks:
  hybrid_network:
    driver: bridge

volumes:
  mysql_data_hybrid:
  redis_data_hybrid:
```

#### 1.3 启动基础设施服务
```bash
# 启动核心基础设施
docker-compose -f docker-compose-hybrid.yml up -d mysql redis

# 等待服务完全启动
echo "等待数据库服务启动..."
sleep 60

# 验证服务状态
docker-compose -f docker-compose-hybrid.yml ps
```

#### 1.4 数据库初始化
```bash
# 执行数据库初始化脚本
docker exec -i mysql-hybrid mysql -u demo -pdemo123 spring_cloud_demo < infrastructure/mysql/init/init.sql

# 验证表结构创建
docker exec -it mysql-hybrid mysql -u demo -pdemo123 spring_cloud_demo -e "SHOW TABLES;"

# 插入测试数据验证
docker exec -it mysql-hybrid mysql -u demo -pdemo123 spring_cloud_demo -e "SELECT COUNT(*) FROM users;"
```

### 第二阶段：本地开发环境配置

#### 2.1 服务配置文件调整

**Eureka Server配置** (`backend/service-discovery/src/main/resources/application.yml`)
```yaml
# 服务注册中心配置
server:
  port: 8761

spring:
  application:
    name: service-discovery

eureka:
  instance:
    hostname: localhost  # 本地运行
    prefer-ip-address: true
  client:
    register-with-eureka: false
    fetch-registry: false
    service-url:
      defaultZone: http://localhost:8761/eureka/
  server:
    enable-self-preservation: false
    eviction-interval-timer-in-ms: 5000

# 混合部署专用配置
---
spring:
  config:
    activate:
      on-profile: hybrid
eureka:
  instance:
    hostname: 192.168.56.101  # 虚拟机IP用于服务注册
  client:
    service-url:
      defaultZone: http://192.168.56.101:8761/eureka/
```

**API Gateway配置** (`backend/api-gateway/src/main/resources/application.yml`)
```yaml
# API网关配置
server:
  port: 8080

spring:
  application:
    name: api-gateway
  data:
    redis:
      host: 192.168.56.101  # 虚拟机Redis
      port: 6379
      timeout: 2000ms

eureka:
  client:
    service-url:
      defaultZone: http://192.168.56.101:8761/eureka/
  instance:
    prefer-ip-address: true

# 混合部署配置
---
spring:
  config:
    activate:
      on-profile: hybrid
  cloud:
    gateway:
      routes:
        - id: user-service
          uri: lb://user-service
          predicates:
            - Path=/api/users/**
          filters:
            - StripPrefix=2
```

**用户服务配置** (`backend/user-service/src/main/resources/application.yml`)
```yaml
# 用户服务配置
server:
  port: 8081

spring:
  application:
    name: user-service
  datasource:
    url: jdbc:mysql://192.168.56.101:3306/spring_cloud_demo?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
    username: demo
    password: demo123
    driver-class-name: com.mysql.cj.jdbc.Driver
  data:
    redis:
      host: 192.168.56.101
      port: 6379

eureka:
  client:
    service-url:
      defaultZone: http://192.168.56.101:8761/eureka/
  instance:
    prefer-ip-address: true

# 开发环境优化配置
---
spring:
  config:
    activate:
      on-profile: dev
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
logging:
  level:
    com.education.user: DEBUG
    org.hibernate.SQL: DEBUG
```

#### 2.2 前端开发配置

**Vite配置文件** (`frontend/vite.config.ts`)
```typescript
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': path.resolve(__dirname, './src')
    }
  },
  server: {
    host: '0.0.0.0',
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',  // 本地API网关
        changeOrigin: true,
        secure: false,
        rewrite: (path) => path.replace(/^\/api/, '/api')
      }
    }
  },
  define: {
    __VUE_PROD_HYDRATION_MISMATCH_DETAILS__: false
  }
})
```

**环境变量配置** (`frontend/.env.development`)
```env
# 开发环境变量
VITE_API_BASE_URL=http://localhost:8080
VITE_WEBSOCKET_URL=ws://localhost:8080
VITE_EUREKA_CONSOLE=http://192.168.56.101:8761
```

### 第三阶段：服务启动与验证

#### 3.1 启动顺序规划

```bash
#!/bin/bash
# HYBRID_STARTUP.sh - 混合部署启动脚本

echo "🚀 Spring Cloud Vue Demo 混合部署启动程序"
echo "=========================================="

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 1. 检查虚拟机服务状态
echo -e "${YELLOW}🔍 检查虚拟机基础设施服务...${NC}"
ssh user@192.168.56.101 "docker-compose -f docker-compose-hybrid.yml ps" || {
    echo -e "${RED}❌ 无法连接到虚拟机或服务未启动${NC}"
    exit 1
}

# 2. 启动本地服务注册中心
echo -e "${YELLOW}🎯 启动Eureka服务注册中心...${NC}"
cd backend/service-discovery
nohup mvn spring-boot:run > eureka.log 2>&1 &
EUREKA_PID=$!
echo "Eureka PID: $EUREKA_PID"
sleep 15

# 3. 启动API网关
echo -e "${YELLOW}🚪 启动API网关服务...${NC}"
cd ../api-gateway
nohup mvn spring-boot:run > gateway.log 2>&1 &
GATEWAY_PID=$!
echo "Gateway PID: $GATEWAY_PID"
sleep 10

# 4. 启动核心业务服务
echo -e "${YELLOW}👤 启动用户服务...${NC}"
cd ../user-service
nohup mvn spring-boot:run > user-service.log 2>&1 &
USER_SERVICE_PID=$!
echo "User Service PID: $USER_SERVICE_PID"
sleep 10

# 5. 启动前端开发服务器
echo -e "${YELLOW}🎨 启动前端开发服务器...${NC}"
cd ../../frontend
npm install
nohup npm run dev > frontend.log 2>&1 &
FRONTEND_PID=$!
echo "Frontend PID: $FRONTEND_PID"

# 6. 验证服务启动状态
echo -e "${YELLOW}📊 验证服务启动状态...${NC}"
sleep 10

# 检查各服务是否正常运行
SERVICES_STATUS=0

# 检查Eureka
if curl -sf http://localhost:8761/actuator/health > /dev/null; then
    echo -e "${GREEN}✅ Eureka服务注册中心启动成功${NC}"
else
    echo -e "${RED}❌ Eureka服务注册中心启动失败${NC}"
    SERVICES_STATUS=1
fi

# 检查API网关
if curl -sf http://localhost:8080/actuator/health > /dev/null; then
    echo -e "${GREEN}✅ API网关启动成功${NC}"
else
    echo -e "${RED}❌ API网关启动失败${NC}"
    SERVICES_STATUS=1
fi

# 检查用户服务
if curl -sf http://localhost:8081/actuator/health > /dev/null; then
    echo -e "${GREEN}✅ 用户服务启动成功${NC}"
else
    echo -e "${RED}❌ 用户服务启动失败${NC}"
    SERVICES_STATUS=1
fi

# 输出最终结果
echo ""
echo "=========================================="
if [ $SERVICES_STATUS -eq 0 ]; then
    echo -e "${GREEN}🎉 所有服务启动成功！${NC}"
    echo ""
    echo "🌐 访问地址:"
    echo "  前端应用: http://localhost:5173"
    echo "  API网关: http://localhost:8080"
    echo "  Eureka控制台: http://localhost:8761"
    echo "  虚拟机MySQL: 192.168.56.101:3306"
    echo "  虚拟机Redis: 192.168.56.101:6379"
    echo ""
    echo "📝 进程PID信息:"
    echo "  Eureka: $EUREKA_PID"
    echo "  Gateway: $GATEWAY_PID"
    echo "  User Service: $USER_SERVICE_PID"
    echo "  Frontend: $FRONTEND_PID"
else
    echo -e "${RED}⚠️  部分服务启动失败，请检查日志文件${NC}"
fi
echo "=========================================="
```

#### 3.2 服务验证测试

```bash
# 创建服务验证脚本
cat > service-validation.sh << 'EOF'
#!/bin/bash

echo "🧪 开始服务验证测试..."
echo "========================"

# 测试1: Eureka服务注册
echo "测试1: Eureka服务注册状态"
curl -s http://localhost:8761/eureka/apps | grep -q "application" && echo "✅ Eureka注册中心正常" || echo "❌ Eureka注册中心异常"

# 测试2: API网关健康检查
echo "测试2: API网关健康状态"
curl -s http://localhost:8080/actuator/health | grep -q "UP" && echo "✅ API网关正常" || echo "❌ API网关异常"

# 测试3: 用户服务接口
echo "测试3: 用户服务接口测试"
curl -s http://localhost:8080/api/users | jq '.' > /dev/null 2>&1 && echo "✅ 用户服务接口正常" || echo "❌ 用户服务接口异常"

# 测试4: 数据库连接
echo "测试4: 数据库连接测试"
mysql -h 192.168.56.101 -u demo -pdemo123 spring_cloud_demo -e "SELECT 1;" > /dev/null 2>&1 && echo "✅ 数据库连接正常" || echo "❌ 数据库连接异常"

# 测试5: Redis连接
echo "测试5: Redis连接测试"
redis-cli -h 192.168.56.101 ping | grep -q "PONG" && echo "✅ Redis连接正常" || echo "❌ Redis连接异常"

echo "========================"
echo "测试完成"
EOF

chmod +x service-validation.sh
./service-validation.sh
```

## 📊 监控与维护

### 实时监控命令

```bash
# 查看本地Java进程
jps -l | grep -E "(Eureka|Gateway|Service)"

# 查看服务日志
tail -f backend/service-discovery/eureka.log
tail -f backend/api-gateway/gateway.log
tail -f backend/user-service/user-service.log
tail -f frontend/frontend.log

# 查看虚拟机Docker容器状态
ssh user@192.168.56.101 "docker-compose -f docker-compose-hybrid.yml ps"

# 查看资源使用情况
htop  # 本地资源监控
ssh user@192.168.56.101 "docker stats"  # 虚拟机容器资源
```

### 日志管理策略

```bash
# 创建日志轮转配置
cat > /etc/logrotate.d/spring-cloud-demo << 'EOF'
/home/user/projects/spring-cloud-vue-demo/backend/*/ *.log {
    daily
    rotate 30
    compress
    delaycompress
    missingok
    notifempty
    create 644 user user
}
EOF

# 设置日志清理脚本
cat > cleanup-logs.sh << 'EOF'
#!/bin/bash
find backend/ -name "*.log" -mtime +7 -delete
find frontend/ -name "*.log" -mtime +7 -delete
echo "旧日志文件清理完成"
EOF
```

## 🔧 故障排除指南

### 常见问题诊断

#### 网络连接问题
```bash
# 诊断网络连通性
echo "=== 网络连通性诊断 ==="
ping -c 4 192.168.56.101
telnet 192.168.56.101 3306
telnet 192.168.56.101 6379
nmap -p 3306,6379,8761,8080,8081 192.168.56.101

# 检查防火墙设置
sudo ufw status
sudo iptables -L
```

#### 服务启动问题
```bash
# 检查端口占用
lsof -i :8761
lsof -i :8080
lsof -i :8081

# 查看服务启动错误
journalctl -f -u docker
docker-compose -f docker-compose-hybrid.yml logs --tail=50

# Java进程诊断
jstack <pid>  # 线程堆栈分析
jstat -gc <pid>  # GC统计
```

#### 数据库相关问题
```bash
# MySQL连接诊断
mysql -h 192.168.56.101 -u demo -pdemo123 -e "SHOW STATUS LIKE 'Threads_connected';"

# 数据库性能分析
mysql -h 192.168.56.101 -u demo -pdemo123 spring_cloud_demo -e "
SHOW ENGINE INNODB STATUS\G
SHOW PROCESSLIST;
"

# 表结构验证
mysql -h 192.168.56.101 -u demo -pdemo123 spring_cloud_demo -e "
SELECT table_name, table_rows 
FROM information_schema.tables 
WHERE table_schema = 'spring_cloud_demo';
"
```

## 🎯 最佳实践建议

### 开发工作流优化

```bash
# 创建开发快捷命令
cat >> ~/.bashrc << 'EOF'

# Spring Cloud Hybrid 开发快捷命令
alias hybrid-up='cd ~/projects/spring-cloud-vue-demo && ./HYBRID_STARTUP.sh'
alias hybrid-down='pkill -f "spring-boot:run" && pkill -f "npm run dev"'
alias hybrid-status='jps -l | grep spring'
alias hybrid-logs='tail -f backend/*/ *.log frontend/ *.log'
alias hybrid-validate='./service-validation.sh'

# 虚拟机管理命令
alias vm-start='VBoxManage startvm "Ubuntu-Dev" --type headless'
alias vm-stop='VBoxManage controlvm "Ubuntu-Dev" savestate'
alias vm-ssh='ssh user@192.168.56.101'

EOF

source ~/.bashrc
```

### 性能调优配置

```properties
# application-performance.yml
# 高性能配置文件
spring:
  datasource:
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5
      connection-timeout: 30000
      idle-timeout: 600000
      max-lifetime: 1800000
      leak-detection-threshold: 60000
  
  jpa:
    properties:
      hibernate:
        order_updates: true
        batch_versioned_data: true
        generate_statistics: false
        
  data:
    redis:
      lettuce:
        pool:
          max-active: 20
          max-idle: 10
          min-idle: 2

# JVM调优参数
# 在IDE运行配置中添加:
# -Xms2g -Xmx4g -XX:+UseG1GC -XX:MaxGCPauseMillis=200
```

### 安全配置建议

```yaml
# docker-compose-security.yml
version: '3.8'

services:
  mysql:
    image: mysql:8.0
    security_opt:
      - no-new-privileges:true
    read_only: false
    tmpfs:
      - /tmp
    environment:
      MYSQL_ROOT_PASSWORD_FILE: /run/secrets/mysql_root_password
    secrets:
      - mysql_root_password

secrets:
  mysql_root_password:
    file: ./secrets/mysql_root_password.txt
```

这个混合部署模式结合了虚拟机的稳定性和本地开发的便利性，既保证了基础设施的一致性，又提供了优秀的开发体验。通过合理的配置和监控，可以实现高效稳定的微服务开发环境。