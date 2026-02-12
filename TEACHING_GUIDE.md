# Spring Cloud + Vue 3 教学演示指南

## 🎯 学习目标

通过本项目的学习和实践，你将掌握：

1. **微服务架构设计** - 理解服务拆分、通信和治理
2. **Spring Cloud生态** - 掌握核心组件的使用
3. **消息队列应用** - Kafka和RabbitMQ的实际场景
4. **分布式事务** - Seata在复杂业务中的应用
5. **AI集成** - Spring AI与业务系统的结合
6. **前端现代化** - Vue 3 + TypeScript最佳实践

## 📚 学习路径

### 第一阶段：环境搭建和基础概念

#### 1.1 环境准备
```bash
# 检查环境
docker --version
java --version
node --version

# 启动基础设施
docker-compose up -d mysql redis kafka rabbitmq seata-server
```

#### 1.2 核心概念理解
- **微服务 vs 单体应用**
- **服务发现机制**
- **API网关作用**
- **消息队列类型**

### 第二阶段：微服务实战

#### 2.1 服务注册发现（Eureka）
```java
// 查看关键代码：service-discovery/src/main/java/com/education/discovery/EurekaServerApplication.java
@EnableEurekaServer
@SpringBootApplication
public class EurekaServerApplication {
    public static void main(String[] args) {
        SpringApplication.run(EurekaServerApplication.class, args);
    }
}
```

**实践任务**：
1. 启动Eureka服务
2. 访问 http://localhost:8761 观察控制台
3. 启动其他服务并观察注册过程

#### 2.2 API网关（Spring Cloud Gateway）
```java
// 查看关键代码：api-gateway/src/main/java/com/education/gateway/config/GatewayConfig.java
@Bean
public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
    return builder.routes()
        .route("user-service", r -> r.path("/api/users/**")
            .filters(f -> f
                .stripPrefix(2)
                .circuitBreaker(config -> config
                    .setName("user-service")
                    .setFallbackUri("forward:/fallback/user")))
            .uri("lb://user-service"))
        .build();
}
```

**实践任务**：
1. 配置路由规则
2. 测试熔断降级
3. 实现限流功能

### 第三阶段：业务服务开发

#### 3.1 用户管理服务
```java
// 查看关键代码：user-service/src/main/java/com/education/user/controller/UserController.java
@RestController
@RequestMapping("/api/users")
public class UserController {

    @PostMapping
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody UserCreateRequest request) {
        UserResponse user = userService.createUser(request);
        return new ResponseEntity<>(user, HttpStatus.CREATED);
    }
}
```

#### 3.2 商品管理 + AI推荐
```java
// 查看关键代码：product-service/src/main/java/com/education/product/service/AIService.java
@Service
public class AIService {

    private final OpenAiChatClient chatClient;

    public List<Product> getRecommendedProducts(String userPreferences) {
        String prompt = "根据用户偏好推荐商品：" + userPreferences;
        String response = chatClient.call(prompt);
        return parseRecommendations(response);
    }
}
```

### 第四阶段：高级特性

#### 4.1 消息队列集成

**Kafka事件流**：
```java
// 订单事件发布
@Component
public class OrderEventProducer {
    @Autowired
    private KafkaTemplate<String, OrderEvent> kafkaTemplate;

    public void publishOrderCreated(Order order) {
        OrderEvent event = new OrderEvent(order);
        kafkaTemplate.send("order.created", event);
    }
}
```

**RabbitMQ任务队列**：
```java
// 邮件通知消费者
@Component
public class EmailNotificationConsumer {

    @RabbitListener(queues = "email.notifications")
    public void handleEmailNotification(EmailMessage message) {
        emailService.sendNotification(message);
    }
}
```

#### 4.2 分布式事务（Seata）
```java
// 分布式事务示例
@Service
public class OrderService {

    @GlobalTransactional(name = "create-order", rollbackFor = Exception.class)
    public Order createOrder(CreateOrderRequest request) {
        // 1. 创建订单
        Order order = orderRepository.save(new Order(request));

        // 2. 扣减库存
        productService.reduceStock(request.getProductId(), request.getQuantity());

        // 3. 扣除用户余额
        userService.deductBalance(request.getUserId(), request.getAmount());

        // 4. 发送通知
        notificationService.sendOrderConfirmation(order);

        return order;
    }
}
```

### 第五阶段：前端开发

#### 5.1 Vue 3 + TypeScript
```typescript
// 组合式API示例
// frontend/src/composables/useProducts.ts
export function useProducts() {
    const products = ref<Product[]>([])
    const loading = ref(false)

    const fetchProducts = async () => {
        loading.value = true
        try {
            const response = await productService.getProducts()
            products.value = response.data
        } finally {
            loading.value = false
        }
    }

    return { products, loading, fetchProducts }
}
```

#### 5.2 实时通知（WebSocket）
```typescript
// 实时通知处理
// frontend/src/composables/useNotifications.ts
export function useNotifications() {
    const notifications = ref<Notification[]>([])

    const connectWebSocket = () => {
        const socket = new SockJS('/api/notifications/ws')
        const stompClient = Stomp.over(socket)

        stompClient.connect({}, () => {
            stompClient.subscribe('/topic/notifications', (message) => {
                notifications.value.push(JSON.parse(message.body))
            })
        })
    }

    return { notifications, connectWebSocket }
}
```

## 🎯 实践练习

### 练习1：微服务通信
**目标**：实现用户服务调用商品服务

**步骤**：
1. 使用Feign客户端声明式调用
2. 实现服务间负载均衡
3. 处理服务降级和熔断

**代码示例**：
```java
@FeignClient(name = "product-service", fallback = ProductServiceFallback.class)
public interface ProductServiceClient {
    @GetMapping("/api/products/{id}")
    Product getProductById(@PathVariable Long id);
}
```

### 练习2：消息队列应用
**目标**：实现订单状态变更通知

**步骤**：
1. 订单创建时发布Kafka消息
2. 通知服务消费消息
3. 通过WebSocket推送前端

### 练习3：分布式事务
**目标**：实现完整的订单业务流程

**步骤**：
1. 创建订单（订单服务）
2. 扣减库存（商品服务）
3. 扣除余额（用户服务）
4. 任一失败时回滚所有操作

## 📊 性能测试

### 负载测试
```bash
# 使用Apache Bench测试用户服务
ab -n 1000 -c 10 http://localhost:8080/api/users

# 使用JMeter测试订单创建
# 配置线程组：100并发用户，1000次请求
```

### 监控指标
- **响应时间**: < 200ms
- **吞吐量**: > 1000 req/sec
- **错误率**: < 1%
- **内存使用**: < 70%

## 🔍 调试技巧

### 服务调试
```bash
# 查看服务日志
docker-compose logs -f user-service

# 进入容器调试
docker-compose exec user-service bash

# 数据库连接
mysql -h localhost -u demo -p spring_cloud_demo
```

### 网络调试
```bash
# 测试服务连通性
curl http://localhost:8761/eureka/apps

# 测试API网关路由
curl http://localhost:8080/api/users/1
```

## 📈 扩展功能

### 1. 安全增强
- JWT认证和授权
- OAuth2单点登录
- API限流和防护

### 2. 监控完善
- Prometheus + Grafana
- ELK日志分析
- 分布式链路追踪

### 3. 部署优化
- Kubernetes部署
- CI/CD流水线
- 蓝绿部署

## 🎓 学习资源

### 官方文档
- [Spring Cloud官方文档](https://spring.io/projects/spring-cloud)
- [Vue 3官方文档](https://vuejs.org/)
- [Element Plus文档](https://element-plus.org/)

### 视频教程
- B站搜索：Spring Cloud微服务实战
- 慕课网：Vue 3 + TypeScript教程

### 开源项目
- [Spring Cloud Samples](https://github.com/spring-cloud-samples)
- [Vue 3 Examples](https://github.com/vuejs/examples)

### 技术社区
- Spring中文社区
- Vue.js中文社区
- 掘金技术文章

## 🏆 项目亮点

1. **完整性**：涵盖微服务全生命周期
2. **实用性**：真实业务场景模拟
3. **教学性**：循序渐进的学习路径
4. **现代化**：使用最新技术栈
5. **扩展性**：易于添加新功能

## 📞 技术支持

遇到问题？请查看：
1. 项目README.md
2. GitHub Issues
3. 技术文档docs/
4. 启动脚本start-demo.sh

---

**🎉 开始你的微服务学习之旅吧！**