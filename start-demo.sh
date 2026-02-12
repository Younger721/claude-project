#!/bin/bash

# Spring Cloud + Vue 教学演示项目启动脚本
# Spring Cloud + Vue Teaching Demo Startup Script

echo "🚀 Starting Spring Cloud + Vue 3 Teaching Demo Project"
echo "=================================================="

# 检查Docker环境
echo "📋 Checking Docker environment..."
if ! command -v docker &> /dev/null; then
    echo "❌ Docker is not installed. Please install Docker first."
    exit 1
fi

if ! command -v docker-compose &> /dev/null; then
    echo "❌ Docker Compose is not installed. Please install Docker Compose first."
    exit 1
fi

# 检查Java环境
echo "📋 Checking Java environment..."
if ! command -v java &> /dev/null; then
    echo "❌ Java is not installed. Please install Java 17+ first."
    exit 1
fi

JAVA_VERSION=$(java -version 2>&1 | head -1 | cut -d'"' -f2)
echo "✅ Java version: $JAVA_VERSION"

# 检查Node.js环境
echo "📋 Checking Node.js environment..."
if ! command -v node &> /dev/null; then
    echo "❌ Node.js is not installed. Please install Node.js 18+ first."
    exit 1
fi

NODE_VERSION=$(node --version)
echo "✅ Node.js version: $NODE_VERSION"

# 启动基础设施服务
echo ""
echo "🏗️  Step 1: Starting Infrastructure Services..."
echo "--------------------------------"
docker-compose up -d mysql redis kafka rabbitmq seata-server

# 等待服务启动
echo "⏳ Waiting for infrastructure services to start..."
sleep 30

# 检查服务状态
echo "📊 Checking infrastructure services status..."
docker-compose ps

# 启动后端微服务（开发环境）
echo ""
echo "🔧 Step 2: Starting Backend Microservices..."
echo "--------------------------------"

# 启动服务注册中心
echo "🎯 Starting Service Discovery (Eureka Server)..."
cd backend/service-discovery
mvn spring-boot:run &
cd ../..

sleep 10

# 启动API网关
echo "🚪 Starting API Gateway..."
cd backend/api-gateway
mvn spring-boot:run &
cd ../..

sleep 5

# 启动用户服务
echo "👤 Starting User Service..."
cd backend/user-service
mvn spring-boot:run &
cd ../..

sleep 5

# 启动商品服务
echo "📦 Starting Product Service..."
cd backend/product-service
mvn spring-boot:run &
cd ../..

sleep 5

# 启动订单服务
echo "📋 Starting Order Service..."
cd backend/order-service
mvn spring-boot:run &
cd ../..

sleep 5

# 启动支付服务
echo "💳 Starting Payment Service..."
cd backend/payment-service
mvn spring-boot:run &
cd ../..

sleep 5

# 启动通知服务
echo "🔔 Starting Notification Service..."
cd backend/notification-service
mvn spring-boot:run &
cd ../..

# 启动前端应用
echo ""
echo "🎨 Step 3: Starting Frontend Application..."
echo "--------------------------------"
cd frontend

# 检查依赖
echo "📦 Installing frontend dependencies..."
npm install

# 启动开发服务器
echo "🚀 Starting Vue 3 development server..."
npm run dev &
cd ..

echo ""
echo "✅ All services started successfully!"
echo "===================================="
echo ""
echo "🌐 Access URLs:"
echo "  Frontend:        http://localhost:3000"
echo "  API Gateway:     http://localhost:8080"
echo "  Eureka Console:  http://localhost:8761"
echo "  RabbitMQ Admin:  http://localhost:15672 (admin/admin123)"
echo ""
echo "📚 Teaching Demo Features:"
echo "  • 微服务注册发现 (Eureka)"
echo "  • API网关路由 (Spring Cloud Gateway)"
echo "  • 用户管理CRUD (User Service)"
echo "  • 商品管理 + AI推荐 (Product Service)"
echo "  • 订单管理 + 分布式事务 (Order Service + Seata)"
echo "  • 消息队列 (Kafka + RabbitMQ)"
echo "  • 实时通知 (WebSocket)"
echo "  • Vue 3 + TypeScript前端"
echo ""
echo "🎯 Quick Test Commands:"
echo "  # 测试用户服务"
echo "  curl http://localhost:8080/api/users"
echo ""
echo "  # 测试商品服务"
echo "  curl http://localhost:8080/api/products"
echo ""
echo "  # 测试服务发现"
echo "  curl http://localhost:8761/eureka/apps"
echo ""
echo "📖 Documentation:"
echo "  README.md - 项目说明文档"
echo "  docs/     - 详细技术文档"
echo ""
echo "🛑 To stop all services:"
echo "  docker-compose down"
echo "  pkill -f 'spring-boot:run'"
echo "  pkill -f 'npm run dev'"
echo ""
echo "Happy Learning! 🎓"