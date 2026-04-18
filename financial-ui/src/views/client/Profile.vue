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
        <div class="edit-icon" v-if="userInfo.name" @click="openEditDialog">
          <el-icon><Edit /></el-icon>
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
        <div class="status-item" @click="goToOrders(0)">
          <el-icon><Wallet /></el-icon>
          <span>待付款</span>
        </div>
        <div class="status-item" @click="goToOrders(1)">
          <el-icon><Clock /></el-icon>
          <span>待确认</span>
        </div>
        <div class="status-item" @click="goToOrders(2)">
          <el-icon><Calendar /></el-icon>
          <span>待采摘</span>
        </div>
        <div class="status-item" @click="goToOrders(3)">
          <el-icon><ChatDotSquare /></el-icon>
          <span>待评价</span>
        </div>
        <div class="status-item" @click="goToOrders(4)">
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
      
      <div class="menu-item" @click="$router.push('/my-coupons')">
        <div class="left">
          <el-icon class="menu-icon c2"><Ticket /></el-icon>
          <span class="menu-text">优惠券</span>
        </div>
        <div class="right">
          <span class="tip-text">{{ availableCouponCount }}张可用</span>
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

    <!-- 编辑个人信息对话框 -->
    <el-dialog
      v-model="editDialogVisible"
      title="编辑个人信息"
      width="90%"
      :close-on-click-modal="false"
      class="edit-dialog"
    >
      <el-form :model="editForm" label-width="80px" class="edit-form">
        <el-form-item label="用户名">
          <el-input v-model="editForm.username" disabled placeholder="用户名不可修改" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="editForm.phone" placeholder="请输入手机号" maxlength="11" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="editForm.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="头像">
          <el-upload
            class="avatar-uploader"
            :action="uploadUrl"
            :headers="uploadHeaders"
            :show-file-list="false"
            :on-success="handleAvatarSuccess"
            :before-upload="beforeAvatarUpload"
          >
            <img v-if="editForm.avatar" :src="editForm.avatar" class="avatar-preview" />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveUserInfo" :loading="saving">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../../store/user'
import { ElMessageBox, ElMessage } from 'element-plus'
import { updateUserInfo } from '../../api/user'
import { getMyCoupons } from '../../api/client'
import {
  ArrowLeft, ArrowRight, Setting, Wallet, Clock,
  ChatDotSquare, Service, Calendar, Ticket,
  LocationInformation, Phone, Edit, Plus
} from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const userInfo = computed(() => {
  return userStore.userInfo || {}
})

// 可用优惠券数量
const availableCouponCount = ref(0)

// 获取可用优惠券数量
const loadAvailableCouponCount = async () => {
  if (!userStore.userInfo?.id) {
    availableCouponCount.value = 0
    return
  }
  
  try {
    const res = await getMyCoupons(userStore.userInfo.id)
    if (res.code === 20000) {
      const allCoupons = res.data || []
      // 筛选可用优惠券：状态为未使用(status=0)且未过期
      const now = new Date()
      availableCouponCount.value = allCoupons.filter(c =>
        c.status === 0 && new Date(c.endTime) > now
      ).length
    }
  } catch (error) {
    console.error('获取优惠券数量失败:', error)
    availableCouponCount.value = 0
  }
}

onMounted(() => {
  loadAvailableCouponCount()
})

// 编辑个人信息相关
const editDialogVisible = ref(false)
const saving = ref(false)
const uploadUrl = '/api/common/upload'
const token = userStore.token || localStorage.getItem('token')
const uploadHeaders = {
  'X-Token': token
}
const editForm = reactive({
  id: null,
  username: '',
  phone: '',
  email: '',
  avatar: ''
})

const formatPhone = (phone) => {
  if (!phone) return ''
  return phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2')
}

const openEditDialog = () => {
  editForm.id = userInfo.value.id
  editForm.username = userInfo.value.name
  editForm.phone = userInfo.value.phone || ''
  editForm.email = userInfo.value.email || ''
  editForm.avatar = userInfo.value.avatar || ''
  editDialogVisible.value = true
}

const handleAvatarSuccess = (response) => {
  if (response.code === 20000) {
    editForm.avatar = response.data
    ElMessage.success('头像上传成功')
  } else {
    ElMessage.error('头像上传失败')
  }
}

const beforeAvatarUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB!')
    return false
  }
  return true
}

const saveUserInfo = async () => {
  saving.value = true
  try {
    const res = await updateUserInfo({
      id: editForm.id,
      phone: editForm.phone,
      email: editForm.email,
      avatar: editForm.avatar
    })
    if (res.code === 20000) {
      ElMessage.success('保存成功')
      // 更新本地存储的用户信息
      userStore.userInfo.phone = editForm.phone
      userStore.userInfo.email = editForm.email
      userStore.userInfo.avatar = editForm.avatar
      editDialogVisible.value = false
    } else {
      ElMessage.error(res.message || '保存失败')
    }
  } catch (error) {
    console.error(error)
    ElMessage.error('系统繁忙，请稍后再试')
  } finally {
    saving.value = false
  }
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

// 跳转到订单列表并筛选状态
const goToOrders = (status) => {
  router.push({
    path: '/my-orders',
    query: { status }
  })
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

.edit-icon {
  margin-left: auto;
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  background: rgba(255,255,255,0.2);
  cursor: pointer;
  transition: all 0.3s;
}

.edit-icon:active {
  background: rgba(255,255,255,0.3);
}

.edit-icon .el-icon {
  font-size: 20px;
  color: white;
}

.avatar-uploader .el-upload {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
}

.avatar-uploader .el-upload:hover {
  border-color: #409EFF;
}

.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 100px;
  height: 100px;
  line-height: 100px;
  text-align: center;
}

.avatar-preview {
  width: 100px;
  height: 100px;
  display: block;
}
</style>
