<template>
  <div class="welcome-container">
    <!-- 顶部导航 -->
    <div class="top-nav">
      <div class="nav-left">
        <h1 class="welcome-logo" @click="enterAsGuest">乡村果园</h1>
      </div>
      <div class="nav-right">
        <span class="nav-link" @click="goToUserLogin">登录</span>
        <span class="nav-divider">|</span>
        <span class="nav-link" @click="goToUserLogin">注册</span>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="main-content">
      <!-- 左侧背景图区域 -->
      <div class="hero-section">
        <div class="hero-bg">
          <div class="hero-overlay">
            <h1>新鲜采摘</h1>
            <h2>体验田园乐趣</h2>
            <p>从果园到餐桌，只需一步</p>
            <el-button type="primary" size="large" @click="enterAsGuest" class="hero-btn">
              立即探索 →
            </el-button>
          </div>
        </div>
      </div>

      <!-- 右侧入口卡片区域 -->
      <div class="entry-section">
        <div class="entry-header">
          <h2>选择您的入口</h2>
          <p>开启您的果园之旅</p>
        </div>

        <div class="entry-cards">
          <!-- 游客浏览 -->
          <div class="entry-card" @click="enterAsGuest">
            <div class="card-icon-wrapper guest">
              <el-icon class="card-icon"><View /></el-icon>
            </div>
            <div class="card-content">
              <h3>游客浏览</h3>
              <p>无需登录，浏览果园信息</p>
            </div>
            <div class="card-arrow">→</div>
          </div>

          <!-- 用户登录 -->
          <div class="entry-card" @click="goToUserLogin">
            <div class="card-icon-wrapper user">
              <el-icon class="card-icon"><User /></el-icon>
            </div>
            <div class="card-content">
              <h3>用户登录</h3>
              <p>登录账号，预约采摘服务</p>
            </div>
            <div class="card-arrow">→</div>
          </div>

          <!-- 管理员登录 -->
          <div class="entry-card" @click="goToAdminLogin">
            <div class="card-icon-wrapper admin">
              <el-icon class="card-icon"><Lock /></el-icon>
            </div>
            <div class="card-content">
              <h3>管理员入口</h3>
              <p>后台管理系统</p>
            </div>
            <div class="card-arrow">→</div>
          </div>
        </div>

        <!-- 底部信息 -->
        <div class="footer-info">
          <div class="info-item">
            <el-icon class="info-icon"><Timer /></el-icon>
            <span>营业时间：08:00 - 18:00</span>
          </div>
          <div class="info-item">
             <el-icon class="info-icon"><Phone /></el-icon>
            <span>联系电话：400-1234-5678</span>
          </div>
          <div class="info-item">
             <el-icon class="info-icon"><Location /></el-icon>
            <span>地址：XX市XX区乡村果园</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { View, User, Lock, Timer, Phone, Location } from '@element-plus/icons-vue'

const router = useRouter()

// 游客浏览 - 直接进入首页
const enterAsGuest = () => {
  router.push('/home')
}

// 用户登录
const goToUserLogin = () => {
  router.push('/user-login')
}

// 管理员登录
const goToAdminLogin = () => {
  router.push('/admin-login')
}
</script>

<style scoped>
.welcome-container {
  min-height: 100vh;
  background: #f8f8f8;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
}

/* 顶部导航 */
.top-nav {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  height: 60px;
  background: white;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 40px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  z-index: 100;
}

.nav-left {
  display: flex;
  align-items: center;
}

.welcome-logo {
  margin: 0;
  font-size: 26px;
  font-weight: 800;
  color: #ff6b00;
  cursor: pointer;
  letter-spacing: 2px;
  line-height: 60px;
  font-family: "PingFang SC", "Microsoft YaHei", sans-serif;
}

.nav-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.nav-link {
  color: #666;
  cursor: pointer;
  font-size: 14px;
  transition: color 0.3s;
  text-decoration: none;
  padding: 6px 12px;
  border-radius: 4px;
}

.nav-link:hover {
  color: #ff6b00;
  background-color: #fff5f0;
}

.nav-divider {
  color: #ddd;
}

/* 主要内容区域 */
.main-content {
  display: flex;
  padding-top: 60px;
  min-height: calc(100vh - 100px);
}

/* 左侧英雄区域 */
.hero-section {
  flex: 1;
  min-height: 500px;
}

.hero-bg {
  height: 100%;
  background: linear-gradient(135deg, #ff6b00 0%, #ff8c42 50%, #ffc107 100%);
  position: relative;
  overflow: hidden;
}

.hero-bg::before {
  content: '';
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: radial-gradient(circle, rgba(255,255,255,0.1) 0%, transparent 50%);
  animation: pulse 4s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.1); }
}

.hero-overlay {
  position: relative;
  z-index: 1;
  height: 100%;
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding: 60px;
  color: white;
}

.hero-overlay h1 {
  font-size: 56px;
  font-weight: bold;
  margin: 0;
  text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.2);
}

.hero-overlay h2 {
  font-size: 36px;
  font-weight: 500;
  margin: 10px 0 20px 0;
  opacity: 0.95;
}

.hero-overlay p {
  font-size: 18px;
  margin: 0 0 30px 0;
  opacity: 0.9;
}

.hero-btn {
  width: fit-content;
  padding: 12px 36px;
  font-size: 16px;
  background: white;
  color: #ff6b00;
  border: none;
  border-radius: 30px;
  font-weight: bold;
  transition: all 0.3s;
}

.hero-btn:hover {
  transform: translateX(5px);
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.2);
}

/* 右侧入口区域 */
.entry-section {
  width: 450px;
  background: white;
  padding: 40px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.entry-header {
  text-align: center;
  margin-bottom: 30px;
}

.entry-header h2 {
  font-size: 24px;
  color: #333;
  margin: 0 0 8px 0;
}

.entry-header p {
  font-size: 14px;
  color: #999;
  margin: 0;
}

/* 入口卡片 */
.entry-cards {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.entry-card {
  display: flex;
  align-items: center;
  padding: 20px;
  background: #fff;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s ease;
  border: 1px solid #eee;
}

.entry-card:hover {
  border-color: #ff6b00;
  background-color: #fff9f5;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

.card-icon-wrapper {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 15px;
  background: #f5f5f5;
}

.card-icon-wrapper.guest {
  color: #4caf50;
  background: #e8f5e9;
}

.card-icon-wrapper.user {
  color: #ff6b00;
  background: #fff3e0;
}

.card-icon-wrapper.admin {
  color: #ff9800;
  background: #fff8e1;
}

.card-icon {
  font-size: 20px;
}

.card-content {
  flex: 1;
}

.card-content h3 {
  font-size: 16px;
  color: #333;
  margin: 0 0 4px 0;
  font-weight: 600;
}

.card-content p {
  font-size: 13px;
  color: #999;
  margin: 0;
}

.card-arrow {
  font-size: 16px;
  color: #ccc;
  transition: all 0.2s;
}

.entry-card:hover .card-arrow {
  color: #ff6b00;
  transform: translateX(3px);
}

/* 底部信息 */
.footer-info {
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #eee;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 0;
  font-size: 13px;
  color: #666;
}

.info-icon {
  font-size: 16px;
}

/* 特色服务 */
.features-section {
  display: flex;
  justify-content: center;
  gap: 60px;
  padding: 40px 20px;
  background: white;
  border-top: 1px solid #eee;
}

.feature-item {
  text-align: center;
}

.feature-icon {
  font-size: 36px;
  margin-bottom: 10px;
}

.feature-item h4 {
  font-size: 16px;
  color: #333;
  margin: 0 0 5px 0;
}

.feature-item p {
  font-size: 13px;
  color: #999;
  margin: 0;
}

/* 响应式适配 */
@media (max-width: 900px) {
  .main-content {
    flex-direction: column;
  }

  .hero-section {
    min-height: 300px;
  }

  .hero-overlay {
    padding: 40px;
    text-align: center;
    align-items: center;
  }

  .hero-overlay h1 {
    font-size: 36px;
  }

  .hero-overlay h2 {
    font-size: 24px;
  }

  .entry-section {
    width: 100%;
  }

  .features-section {
    flex-wrap: wrap;
    gap: 30px;
  }

  .feature-item {
    width: 40%;
  }
}

@media (max-width: 480px) {
  .top-nav {
    padding: 0 20px;
  }

  .hero-overlay h1 {
    font-size: 28px;
  }

  .hero-overlay h2 {
    font-size: 18px;
  }

  .entry-section {
    padding: 20px;
  }
}
</style>
