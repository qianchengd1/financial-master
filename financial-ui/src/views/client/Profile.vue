<template>
  <div class="profile-container">
    <!-- 头部区域 -->
    <div class="profile-header">
      <div class="header-top">
        <span class="back-icon" @click="$router.push('/home')">
           <el-icon><ArrowLeft /></el-icon>
        </span>
        <h1 class="page-title">个人中心</h1>
        <span class="settings-icon">
           <el-icon><Setting /></el-icon>
        </span>
      </div>
      
      <div class="user-card">
        <div class="avatar-box">
          <el-avatar :size="70" :src="userInfo.avatar || 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'" />
        </div>
        <div class="info-box">
          <h2 class="username">{{ userInfo.name || '登录/注册' }}</h2>
          <div class="user-tags" v-if="userInfo.name">
            <span class="tag">普通会员</span>
            <span class="tag phone">{{ formatPhone(userInfo.phone) || '未绑定手机' }}</span>
          </div>
          <div class="login-tip" v-else @click="$router.push('/user-login')">
            点击登录享受更多权益
          </div>
        </div>
      </div>
      
      <!-- 会员权益卡片 -->
      <div class="vip-card">
         <div class="vip-left">
           <span class="vip-icon">👑</span>
           <div class="vip-text">
             <div class="vip-title">SUPER 会员</div>
             <div class="vip-desc">开通立享 95 折优惠</div>
           </div>
         </div>
         <div class="vip-btn">立即开通</div>
      </div>
    </div>

    <!-- 订单状态栏 -->
    <div class="order-status-panel">
      <div class="panel-header" @click="$router.push('/my-orders')">
        <span class="title">我的预约</span>
        <span class="more">全部预约 <el-icon><ArrowRight /></el-icon></span>
      </div>
      <div class="status-grid">
        <div class="status-item">
          <el-icon><Wallet /></el-icon>
          <span>待付款</span>
        </div>
        <div class="status-item">
          <el-icon><Clock /></el-icon>
          <span>待确认</span>
        </div>
        <div class="status-item">
          <el-icon><Calendar /></el-icon>
          <span>待采摘</span>
        </div>
        <div class="status-item">
          <el-icon><ChatDotSquare /></el-icon>
          <span>待评价</span>
        </div>
        <div class="status-item">
          <el-icon><Service /></el-icon>
          <span>退款/售后</span>
        </div>
      </div>
    </div>

    <!-- 功能菜单列表 -->
    <div class="menu-list-card">
      <div class="menu-item" @click="$router.push('/booking')">
        <div class="left">
          <el-icon class="menu-icon c1"><Calendar /></el-icon>
          <span class="menu-text">我的预约</span>
        </div>
        <el-icon class="arrow"><ArrowRight /></el-icon>
      </div>
      
      <div class="menu-item">
        <div class="left">
          <el-icon class="menu-icon c2"><Ticket /></el-icon>
          <span class="menu-text">优惠券</span>
        </div>
        <div class="right">
          <span class="tip-text">2张可用</span>
          <el-icon class="arrow"><ArrowRight /></el-icon>
        </div>
      </div>
      
      <div class="menu-item" @click="$router.push('/home')">
        <div class="left">
          <el-icon class="menu-icon c3"><LocationInformation /></el-icon>
          <span class="menu-text">果园导航</span>
        </div>
        <el-icon class="arrow"><ArrowRight /></el-icon>
      </div>
      
      <div class="menu-item">
        <div class="left">
          <el-icon class="menu-icon c4"><Phone /></el-icon>
          <span class="menu-text">联系客服</span>
        </div>
        <div class="right">
          <span class="tip-text">9:00-22:00</span>
          <el-icon class="arrow"><ArrowRight /></el-icon>
        </div>
      </div>
    </div>
    
    <div class="logout-section" v-if="userInfo.name">
      <el-button class="logout-btn" @click="handleLogout">退出登录</el-button>
    </div>

    <!-- 底部导航占位 -->
    <div class="bottom-spacer"></div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../../store/user'
import { ElMessageBox } from 'element-plus'
import {
  ArrowLeft, ArrowRight, Setting, Wallet, Clock,
  ChatDotSquare, Service, Calendar, Ticket,
  LocationInformation, Phone
} from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const userInfo = computed(() => {
  return userStore.userInfo || {}
})

const formatPhone = (phone) => {
  if (!phone) return ''
  return phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2')
}

const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await userStore.logout()
    router.push('/')
  }).catch(() => {})
}
</script>

<style scoped>
.profile-container {
  min-height: 100vh;
  background-color: #f5f5f5;
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif;
}

.profile-header {
  background: linear-gradient(135deg, #ff9a00 0%, #ff6b00 100%);
  padding: 20px 20px 60px; /* 底部留白给vip卡片 */
  color: white;
  position: relative;
}

.header-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 25px;
}

.page-title {
  font-size: 18px;
  font-weight: 600;
  margin: 0;
}

.back-icon, .settings-icon {
  font-size: 20px;
  cursor: pointer;
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.user-card {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 0 10px;
}

.avatar-box {
  border: 2px solid rgba(255,255,255,0.6);
  border-radius: 50%;
  padding: 2px;
}

.username {
  font-size: 20px;
  margin: 0 0 8px;
  font-weight: 600;
}

.user-tags {
  display: flex;
  gap: 8px;
}

.tag {
  background: rgba(0,0,0,0.2);
  padding: 2px 8px;
  border-radius: 10px;
  font-size: 11px;
}

.login-tip {
  font-size: 13px;
  opacity: 0.9;
  cursor: pointer;
  text-decoration: underline;
}

/* VIP Card */
.vip-card {
  background: linear-gradient(to right, #333, #444);
  color: #ffd700;
  border-radius: 12px 12px 0 0;
  padding: 15px 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  position: absolute;
  bottom: 0;
  left: 20px;
  right: 20px;
  height: 50px;
}

.vip-left {
  display: flex;
  align-items: center;
  gap: 10px;
}

.vip-icon {
  font-size: 20px;
}

.vip-title {
  font-size: 14px;
  font-weight: bold;
  line-height: 1.2;
}

.vip-desc {
  font-size: 10px;
  opacity: 0.8;
}

.vip-btn {
  background: linear-gradient(to right, #ffd700, #ffaa00);
  color: #333;
  font-size: 12px;
  padding: 4px 10px;
  border-radius: 12px;
  font-weight: bold;
}

/* 订单状态 */
.order-status-panel {
  background: white;
  border-radius: 12px;
  margin: 15px 15px;
  padding: 15px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.02);
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  cursor: pointer;
}

.panel-header .title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.panel-header .more {
  font-size: 12px;
  color: #999;
  display: flex;
  align-items: center;
}

.status-grid {
  display: flex;
  justify-content: space-between;
}

.status-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  color: #666;
  cursor: pointer;
}

.status-item .el-icon {
  font-size: 24px;
  color: #666;
  margin-bottom: 2px;
}

/* 菜单列表 */
.menu-list-card {
  background: white;
  border-radius: 12px;
  margin: 0 15px 20px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0,0,0,0.02);
}

.menu-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 18px 15px;
  border-bottom: 1px solid #f9f9f9;
  cursor: pointer;
  transition: background 0.2s;
}

.menu-item:active {
  background: #f9f9f9;
}

.menu-item:last-child {
  border-bottom: none;
}

.menu-item .left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.menu-icon {
  font-size: 18px;
}

.menu-icon.c1 { color: #ff6b00; }
.menu-icon.c2 { color: #f56c6c; }
.menu-icon.c3 { color: #409eff; }
.menu-icon.c4 { color: #67c23a; }

.menu-text {
  font-size: 15px;
  color: #333;
}

.menu-item .right {
  display: flex;
  align-items: center;
  gap: 8px;
}

.tip-text {
  font-size: 12px;
  color: #999;
}

.arrow {
  color: #ccc;
  font-size: 16px;
}

.logout-section {
  margin: 20px 15px;
}

.logout-btn {
  width: 100%;
  height: 44px;
  border-radius: 22px;
  font-size: 16px;
  background: white;
  border: 1px solid #ddd;
  color: #ff4400;
}

.bottom-spacer {
  height: 60px;
}

/* 响应式 */
@media (max-width: 480px) {
  .profile-header {
    padding-bottom: 50px;
  }
}
</style>
