<template>
  <div class="my-coupons-container">
    <!-- 头部 -->
    <div class="page-header">
      <span class="back-icon" @click="$router.back()">
        <el-icon><ArrowLeft /></el-icon>
      </span>
      <h1 class="page-title">我的优惠券</h1>
      <span class="placeholder"></span>
    </div>

    <!-- 优惠券标签页 -->
    <div class="coupon-tabs">
      <div 
        class="tab-item" 
        :class="{ active: activeTab === 'available' }"
        @click="activeTab = 'available'"
      >
        可使用({{ availableCoupons.length }})
      </div>
      <div 
        class="tab-item" 
        :class="{ active: activeTab === 'used' }"
        @click="activeTab = 'used'"
      >
        已使用({{ usedCoupons.length }})
      </div>
      <div 
        class="tab-item" 
        :class="{ active: activeTab === 'expired' }"
        @click="activeTab = 'expired'"
      >
        已过期({{ expiredCoupons.length }})
      </div>
    </div>

    <!-- 优惠券列表 -->
    <div class="coupon-list" v-loading="loading">
      <!-- 可使用 -->
      <template v-if="activeTab === 'available'">
        <div v-if="availableCoupons.length > 0" class="coupons-grid">
          <div 
            class="coupon-card available" 
            v-for="coupon in availableCoupons" 
            :key="coupon.id"
          >
            <div class="coupon-left">
              <div class="coupon-value">
                <span class="symbol">¥</span>
                <span class="amount">{{ coupon.amount || coupon.discount }}</span>
              </div>
              <div class="coupon-condition">满{{ coupon.minOrderAmount || coupon.minAmount }}可用</div>
            </div>
            <div class="coupon-right">
              <div class="coupon-name">{{ coupon.name }}</div>
              <div class="coupon-desc">{{ coupon.description || '全场通用' }}</div>
              <div class="coupon-time">
                <el-icon><Clock /></el-icon>
                {{ formatDate(coupon.endTime) }} 到期
              </div>
            </div>
            <div class="coupon-tag">可用</div>
          </div>
        </div>
        <el-empty v-else description="暂无可用优惠券" />
      </template>

      <!-- 已使用 -->
      <template v-if="activeTab === 'used'">
        <div v-if="usedCoupons.length > 0" class="coupons-grid">
          <div 
            class="coupon-card used" 
            v-for="coupon in usedCoupons" 
            :key="coupon.id"
          >
            <div class="coupon-left">
              <div class="coupon-value">
                <span class="symbol">¥</span>
                <span class="amount">{{ coupon.amount || coupon.discount }}</span>
              </div>
              <div class="coupon-condition">满{{ coupon.minOrderAmount || coupon.minAmount }}可用</div>
            </div>
            <div class="coupon-right">
              <div class="coupon-name">{{ coupon.name }}</div>
              <div class="coupon-desc">{{ coupon.description || '全场通用' }}</div>
              <div class="coupon-time">
                <el-icon><Clock /></el-icon>
                使用于 {{ formatDate(coupon.usedTime) }}
              </div>
            </div>
            <div class="coupon-tag used-tag">已使用</div>
          </div>
        </div>
        <el-empty v-else description="暂无已使用优惠券" />
      </template>

      <!-- 已过期 -->
      <template v-if="activeTab === 'expired'">
        <div v-if="expiredCoupons.length > 0" class="coupons-grid">
          <div 
            class="coupon-card expired" 
            v-for="coupon in expiredCoupons" 
            :key="coupon.id"
          >
            <div class="coupon-left">
              <div class="coupon-value">
                <span class="symbol">¥</span>
                <span class="amount">{{ coupon.amount || coupon.discount }}</span>
              </div>
              <div class="coupon-condition">满{{ coupon.minOrderAmount || coupon.minAmount }}可用</div>
            </div>
            <div class="coupon-right">
              <div class="coupon-name">{{ coupon.name }}</div>
              <div class="coupon-desc">{{ coupon.description || '全场通用' }}</div>
              <div class="coupon-time">
                <el-icon><Clock /></el-icon>
                已于 {{ formatDate(coupon.endTime) }} 过期
              </div>
            </div>
            <div class="coupon-tag expired-tag">已过期</div>
          </div>
        </div>
        <el-empty v-else description="暂无已过期优惠券" />
      </template>
    </div>

    <!-- 底部导航占位 -->
    <div class="bottom-spacer"></div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../../store/user'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Clock } from '@element-plus/icons-vue'
import { getMyCoupons } from '../../api/client'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const activeTab = ref('available')
const availableCoupons = ref([])
const usedCoupons = ref([])
const expiredCoupons = ref([])

// 格式化日期
const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}

// 加载我的优惠券
const loadMyCoupons = async () => {
  if (!userStore.userInfo?.id) {
    ElMessage.warning('请先登录')
    router.push('/user-login')
    return
  }

  loading.value = true
  try {
    const res = await getMyCoupons(userStore.userInfo.id)
    if (res.code === 20000) {
      const allCoupons = res.data || []
      // 分类优惠券
      const now = new Date()
      availableCoupons.value = allCoupons.filter(c => c.status === 0 && new Date(c.endTime) > now)
      usedCoupons.value = allCoupons.filter(c => c.status === 1)
      expiredCoupons.value = allCoupons.filter(c => c.status === 0 && new Date(c.endTime) <= now)
    } else {
      ElMessage.error(res.message || '加载优惠券失败')
    }
  } catch (error) {
    console.error('加载优惠券失败:', error)
    ElMessage.error('加载优惠券失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadMyCoupons()
})
</script>

<style scoped>
.my-coupons-container {
  min-height: 100vh;
  background-color: #f5f5f5;
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif;
}

.page-header {
  background: linear-gradient(135deg, #ff9a00 0%, #ff6b00 100%);
  padding: 15px 20px;
  color: white;
  display: flex;
  justify-content: space-between;
  align-items: center;
  position: sticky;
  top: 0;
  z-index: 100;
}

.page-title {
  font-size: 18px;
  font-weight: 600;
  margin: 0;
}

.back-icon, .placeholder {
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
}

/* 标签页 */
.coupon-tabs {
  display: flex;
  background: white;
  padding: 0 15px;
  border-bottom: 1px solid #eee;
}

.tab-item {
  flex: 1;
  text-align: center;
  padding: 15px 0;
  font-size: 14px;
  color: #666;
  cursor: pointer;
  position: relative;
  transition: all 0.3s;
}

.tab-item.active {
  color: #ff6b00;
  font-weight: 600;
}

.tab-item.active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 40px;
  height: 3px;
  background: #ff6b00;
  border-radius: 2px;
}

/* 优惠券列表 */
.coupon-list {
  padding: 15px;
}

.coupons-grid {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.coupon-card {
  background: white;
  border-radius: 12px;
  display: flex;
  overflow: hidden;
  position: relative;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.coupon-card.available {
  border: 1px solid #ff6b00;
}

.coupon-card.used,
.coupon-card.expired {
  opacity: 0.7;
  filter: grayscale(30%);
}

.coupon-left {
  width: 100px;
  background: linear-gradient(135deg, #ff9a00 0%, #ff6b00 100%);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 15px 10px;
  color: white;
}

.coupon-card.used .coupon-left,
.coupon-card.expired .coupon-left {
  background: #999;
}

.coupon-value {
  display: flex;
  align-items: baseline;
}

.coupon-value .symbol {
  font-size: 14px;
  margin-right: 2px;
}

.coupon-value .amount {
  font-size: 28px;
  font-weight: bold;
}

.coupon-condition {
  font-size: 11px;
  margin-top: 5px;
  opacity: 0.9;
}

.coupon-right {
  flex: 1;
  padding: 15px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.coupon-name {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin-bottom: 5px;
}

.coupon-desc {
  font-size: 12px;
  color: #999;
  margin-bottom: 8px;
}

.coupon-time {
  font-size: 11px;
  color: #999;
  display: flex;
  align-items: center;
  gap: 4px;
}

.coupon-tag {
  position: absolute;
  top: 10px;
  right: 10px;
  background: #ff6b00;
  color: white;
  font-size: 10px;
  padding: 2px 8px;
  border-radius: 10px;
}

.used-tag {
  background: #999;
}

.expired-tag {
  background: #999;
}

.bottom-spacer {
  height: 70px;
}

/* 响应式 */
@media (max-width: 480px) {
  .coupon-left {
    width: 80px;
    padding: 10px 5px;
  }

  .coupon-value .amount {
    font-size: 22px;
  }

  .coupon-condition {
    font-size: 10px;
  }
}
</style>
