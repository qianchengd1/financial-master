<template>
  <!-- 管理端布局 -->
  <el-container v-if="isAdminLayout" style="height: 100vh; border: 1px solid #eee">
    <el-aside width="220px" style="background-color: #304156;">
      <div class="admin-logo">
        <span>🍎 果园采摘记账系统</span>
      </div>
      <el-menu 
        :default-openeds="['1', '2', '3']" 
        router
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409eff"
      >
        <el-menu-item index="/dashboard">
          <el-icon><DataAnalysis /></el-icon>
          <span>数据仪表盘</span>
        </el-menu-item>
        
        <el-sub-menu index="1">
          <template #title>
            <el-icon><Shop /></el-icon>
            <span>果园管理</span>
          </template>
          <el-menu-item index="/orchard">果园信息</el-menu-item>
          <el-menu-item index="/fruit">水果管理</el-menu-item>
          <el-menu-item index="/schedule">预约配置</el-menu-item>
        </el-sub-menu>
        
        <el-sub-menu index="2">
          <template #title>
            <el-icon><Document /></el-icon>
            <span>订单管理</span>
          </template>
          <el-menu-item index="/order">订单列表</el-menu-item>
        </el-sub-menu>
        
        <el-sub-menu index="3">
          <template #title>
            <el-icon><Present /></el-icon>
            <span>营销管理</span>
          </template>
          <el-menu-item index="/activity">活动公告</el-menu-item>
          <el-menu-item index="/coupon">优惠券</el-menu-item>
        </el-sub-menu>
        
        <el-sub-menu index="4">
          <template #title>
            <el-icon><ChatDotSquare /></el-icon>
            <span>互动管理</span>
          </template>
          <el-menu-item index="/comment">评论审核</el-menu-item>
        </el-sub-menu>
        
        <el-sub-menu index="5">
          <template #title>
            <el-icon><User /></el-icon>
            <span>系统管理</span>
          </template>
          <el-menu-item index="/user">用户管理</el-menu-item>
        </el-sub-menu>
      </el-menu>
    </el-aside>
    
    <el-container>
      <el-header style="text-align: right; font-size: 12px; background-color: #fff; box-shadow: 0 1px 4px rgba(0,21,41,.08);">
        <el-dropdown>
          <span class="user-info">
            <el-icon style="margin-right: 8px;"><User /></el-icon>
            {{ userInfo.username || '管理员' }}
            <el-icon style="margin-left: 5px;"><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item @click="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </el-header>
      
      <el-main style="background-color: #f0f2f5;">
        <router-view />
      </el-main>
    </el-container>
  </el-container>

  <!-- 用户端/公共页面布局 - 无侧边栏 -->
  <div v-else class="client-layout">
    <router-view />
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { 
  User, Document, Shop, Present, ChatDotSquare, 
  DataAnalysis, ArrowDown
} from '@element-plus/icons-vue'
import { useUserStore } from './store/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const userInfo = ref({})

// 计算是否使用管理端布局
const isAdminLayout = computed(() => {
  return route.meta.role === 'admin'
})

onMounted(() => {
  // 如果有token，自动获取用户信息
  if (userStore.token) {
    userStore.getUserInfo().then(() => {
      userInfo.value = userStore.userInfo || {}
    })
  } else {
    // 没有token，使用本地存储的用户信息（可能不完整）
    userInfo.value = userStore.userInfo || {}
  }
})

// 监听路由变化更新用户信息
watch(() => route.path, () => {
  // 只有在有token的情况下才更新用户信息
  if (userStore.token) {
    userInfo.value = userStore.userInfo || {}
  }
})

const logout = () => {
  userStore.logout()
  router.push('/')
}
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

.admin-logo {
  height: 60px;
  line-height: 60px;
  text-align: center;
  color: #fff;
  font-size: 16px;
  font-weight: bold;
  background-color: #ff6b00;
}

.el-header {
  color: #333;
  line-height: 60px;
}

.el-aside {
  color: #333;
}

.el-menu {
  border-right: none;
}

.user-info {
  cursor: pointer;
  display: flex;
  align-items: center;
  color: #333;
}

.app-container {
  padding: 20px;
  background: #fff;
  border-radius: 4px;
}

.client-layout {
  min-height: 100vh;
  background-color: #f5f5f5;
}
</style>
