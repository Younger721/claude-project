<template>
  <div id="app">
    <el-container style="min-height: 100vh">
      <!-- 导航栏 -->
      <el-header class="header">
        <NavigationBar />
      </el-header>

      <!-- 主要内容区域 -->
      <el-main class="main-content">
        <router-view />
      </el-main>

      <!-- 页脚 -->
      <el-footer class="footer">
        <div class="footer-content">
          <p>
            Spring Cloud + Vue 3 教学演示项目 -
            <a href="https://github.com/your-repo" target="_blank">GitHub</a>
          </p>
          <p class="tech-stack">
            技术栈: Spring Boot 3.x, Spring Cloud, MySQL, Redis, Kafka, RabbitMQ, Seata, Vue 3, TypeScript
          </p>
        </div>
      </el-footer>
    </el-container>
  </div>
</template>

<script setup lang="ts">
import NavigationBar from '@/components/layout/NavigationBar.vue'
</script>

<style scoped>
.header {
  background-color: #409eff;
  color: white;
  padding: 0;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.main-content {
  background-color: #f5f5f5;
  padding: 20px;
}

.footer {
  background-color: #fff;
  border-top: 1px solid #e4e7ed;
  text-align: center;
  color: #666;
}

.footer-content {
  padding: 20px 0;
}

.footer-content p {
  margin: 5px 0;
}

.tech-stack {
  font-size: 12px;
  color: #909399;
}

a {
  color: #409eff;
  text-decoration: none;
}

a:hover {
  text-decoration: underline;
}
</style>