# Spring Cloud + Vue 3 微服务教学演示项目

## 🎯 项目概述

这是一个以教学为目的的完整微服务架构项目，展示了现代Java后端和Vue前端的整合应用。项目采用Spring Cloud微服务架构，集成了Kafka、RabbitMQ、Seata、Spring AI等主流技术栈。

## 🏗️ 技术架构

### 后端技术栈
- **Spring Boot 3.2.x** - 基础框架
- **Spring Cloud 2023.0.x** - 微服务框架
- **Spring Cloud Gateway** - API网关
- **Netflix Eureka** - 服务注册与发现
- **Apache Kafka** - 事件流处理
- **RabbitMQ** - 消息队列
- **Seata** - 分布式事务管理
- **Spring AI** - AI集成（OpenAI）
- **MySQL 8.0** - 主数据库
- **Redis** - 缓存和会话存储

### 前端技术栈
- **Vue 3.x** - 渐进式框架
- **TypeScript** - 类型安全
- **Element Plus** - UI组件库
- **Pinia** - 状态管理
- **Vue Router 4** - 路由管理
- **Axios** - HTTP客户端
- **WebSocket** - 实时通信

### 基础设施
- **Docker & Docker Compose** - 容器化部署
- **Nginx** - 反向代理
- **Portainer** - 容器管理（可选）

## 📁 项目结构

```
spring-cloud-vue-demo/
├── backend/                    # 后端微服务
│   ├── service-discovery/      # Eureka服务注册中心
│   ├── api-gateway/           # Spring Cloud Gateway网关
│   ├── user-service/          # 用户管理服务
│   ├── product-service/       # 商品管理服务 + Spring AI
│   ├── order-service/         # 订单管理服务 + Seata事务
│   ├── payment-service/       # 支付服务
│   ├── notification-service/  # 通知服务 + 消息队列
│   └── common-lib/            # 公共库
├── frontend/                  # Vue 3前端应用
│   ├── src/
│   │   ├── components/        # 可复用组件
│   │   ├── views/            # 页面视图
│   │   ├── stores/           # Pinia状态管理
│   │   ├── services/         # API服务
│   │   ├── composables/      # 组合式API
│   │   └── types/            # TypeScript类型定义
├── infrastructure/           # 基础设施配置
│   ├── mysql/               # 数据库初始化脚本
│   ├── seata/               # Seata配置
├── docker-compose.yml       # 容器编排
└── docs/                    # 项目文档
```

## 🚀 快速开始

### 前置条件
- Java 17+
- Node.js 18+
- Docker & Docker Compose
- MySQL 8.0+
- Redis

### 1. 环境准备

```bash
# 克隆项目
git clone [your-repo-url]
cd spring-cloud-vue-demo

# 启动基础设施服务
docker-compose up -d mysql redis kafka rabbitmq seata-server

# 等待服务启动完成
docker-compose ps
```

### 2. 启动后端服务

```bash
# 启动服务注册中心
cd backend/service-discovery
mvn spring-boot:run

# 启动API网关
cd backend/api-gateway
mvn spring-boot:run

# 启动用户服务
cd backend/user-service
mvn spring-boot:run

# 启动商品服务
cd backend/product-service
mvn spring-boot:run

# 启动订单服务
cd backend/order-service
mvn spring-boot:run
```

### 3. 启动前端应用

```bash
cd frontend
npm install
npm run dev
```

### 4. 一键启动（推荐）

```bash
# 使用Docker Compose启动所有服务
docker-compose up -d

# 访问应用
# 前端: http://localhost:3000
# 后端API: http://localhost:8080
# Eureka控制台: http://localhost:8761
```

## 🎯 教学要点

### 1. 微服务架构
- **服务拆分原则**: 按业务边界拆分
- **服务注册发现**: Eureka实现
- **API网关**: 统一入口，路由转发
- **负载均衡**: Ribbon实现

### 2. 消息队列
- **Kafka**: 事件流处理，订单事件
- **RabbitMQ**: 任务队列，邮件通知
- **消息确认**: 确保消息可靠性
- **死信队列**: 处理失败消息

### 3. 分布式事务
- **Seata AT模式**: 2PC实现
- **事务补偿**: 回滚机制
- **全局事务ID**: 事务追踪
- **幂等性**: 防止重复提交

### 4. Spring AI集成
- **OpenAI API**: 商品推荐
- **用户画像**: 行为分析
- **智能客服**: 对话系统
- **AIGC**: 内容生成

### 5. 前端现代化
- **Composition API**: Vue 3新特性
- **Pinia状态管理**: 集中式状态
- **TypeScript**: 类型安全
- **组件化开发**: 可复用组件

## 🔧 API接口文档

### 用户管理
- `GET /api/users` - 获取用户列表
- `GET /api/users/{id}` - 获取用户详情
- `POST /api/users` - 创建用户
- `PUT /api/users/{id}` - 更新用户
- `DELETE /api/users/{id}` - 删除用户

### 商品管理
- `GET /api/products` - 获取商品列表
- `GET /api/products/{id}` - 获取商品详情
- `POST /api/products` - 创建商品
- `PUT /api/products/{id}` - 更新商品
- `GET /api/products/{id}/recommendations` - AI推荐

### 订单管理
- `POST /api/orders` - 创建订单（分布式事务）
- `GET /api/orders/{id}` - 获取订单详情
- `PUT /api/orders/{id}/status` - 更新订单状态
- `GET /api/orders/user/{userId}` - 获取用户订单

### 支付服务
- `POST /api/payments` - 创建支付
- `GET /api/payments/{id}` - 获取支付详情
- `POST /api/payments/webhook` - 支付回调

### 通知服务
- `GET /api/notifications/user/{userId}` - 获取用户通知
- `PUT /api/notifications/{id}/read` - 标记已读
- `WebSocket /ws/notifications` - 实时通知

## 📊 监控和运维

### 健康检查
- **Spring Boot Actuator**: 应用健康监控
- **Eureka**: 服务注册状态
- **Docker**: 容器状态监控

### 日志管理
- **集中式日志**: ELK Stack集成
- **日志级别**: 动态调整
- **链路追踪**: Sleuth + Zipkin

### 性能监控
- **JVM指标**: 内存、线程、GC
- **数据库监控**: 连接池、慢查询
- **缓存监控**: Redis性能

## 🧪 测试

### 单元测试
```bash
# 后端测试
mvn test

# 前端测试
npm test
```

### 集成测试
```bash
# 启动测试环境
docker-compose -f docker-compose.test.yml up

# 运行集成测试
mvn verify
```

### 端到端测试
```bash
# 启动完整环境
docker-compose up

# 运行E2E测试（需安装Cypress）
npm run test:e2e
```

## 📚 学习路径

### 初级：基础概念
1. **微服务基础**: 理解微服务架构
2. **Spring Boot**: 快速构建应用
3. **RESTful API**: 接口设计规范
4. **Vue基础**: 前端开发入门

### 中级：核心功能
1. **服务注册发现**: Eureka实践
2. **API网关**: Gateway配置
3. **数据库操作**: JPA和MyBatis
4. **前端路由**: Vue Router使用

### 高级：复杂场景
1. **分布式事务**: Seata应用
2. **消息队列**: Kafka和RabbitMQ
3. **缓存策略**: Redis应用
4. **AI集成**: Spring AI实战

### 专家：运维和监控
1. **容器化**: Docker深度应用
2. **监控告警**: Prometheus + Grafana
3. **日志分析**: ELK Stack
4. **性能调优**: JVM优化

## 🤝 贡献指南

1. **Fork项目**
2. **创建Feature分支** (`git checkout -b feature/AmazingFeature`)
3. **提交更改** (`git commit -m 'Add some AmazingFeature'`)
4. **推送到分支** (`git push origin feature/AmazingFeature`)
5. **创建Pull Request**

## 📝 开发规范

### 代码规范
- **后端**: Google Java Style Guide
- **前端**: Airbnb JavaScript Style Guide
- **Git提交**: Conventional Commits

### 分支策略
- **main**: 生产环境代码
- **develop**: 开发分支
- **feature/**: 功能开发分支
- **hotfix/**: 紧急修复分支

## 📞 技术支持

### 常见问题
1. **端口冲突**: 检查端口占用情况
2. **数据库连接**: 验证MySQL配置
3. **Redis连接**: 检查Redis服务状态
4. **服务注册**: 确认Eureka状态

### 联系方式
- **Issues**: GitHub Issues
- **Discussions**: GitHub Discussions
- **Wiki**: 项目Wiki文档

## 📄 许可证

本项目采用MIT许可证 - 查看 [LICENSE](LICENSE) 文件了解详情

## 🙋‍♂️ 致谢

感谢以下开源项目的贡献：
- [Spring Cloud](https://spring.io/projects/spring-cloud)
- [Vue.js](https://vuejs.org/)
- [Element Plus](https://element-plus.org/)
- [MySQL](https://www.mysql.com/)
- [Redis](https://redis.io/)

## 📈 版本历史

- **v1.0.0** - 初始版本，基础微服务架构
- **v1.1.0** - 添加消息队列支持
- **v1.2.0** - 集成Seata分布式事务
- **v1.3.0** - 添加Spring AI功能
- **v1.4.0** - 完善前端Vue应用

---

**⭐ 如果这个项目对你有帮助，请给个Star支持一下！**