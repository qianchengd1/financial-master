<template>
  <div class="home-container">
    <!-- 顶部导航栏 -->
    <div class="site-header">
      <div class="container header-content">
        <div class="logo" @click="$router.push('/home')">
          <span class="logo-text">乡村果园</span>
        </div>
        <div class="search-bar">
          <el-input
            v-model="searchQuery"
            placeholder="搜索新鲜水果..."
            class="search-input"
            prefix-icon="Search"
            @keyup.enter="handleSearch"
          >
            <template #append>
              <el-button type="primary" @click="handleSearch">搜索</el-button>
            </template>
          </el-input>
        </div>
        <div class="user-actions">
          <div class="action-item" @click="$router.push('/my-orders')">
            <el-icon><List /></el-icon>
            <span>我的订单</span>
          </div>
          <div class="action-item" @click="handleProfileClick">
            <el-icon><User /></el-icon>
            <span>{{ userInfo.name }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 主要内容区 -->
    <div class="main-content">
      <div class="container">
        <!-- 首屏：分类+轮播 -->
        <div class="hero-section">
          <!-- 左侧分类菜单 -->
          <div class="category-menu">
            <div class="cat-item" :class="{ active: currentCategory === '' }" @click="handleCategoryChange('')">
              <span>全部商品</span>
              <el-icon><ArrowRight /></el-icon>
            </div>
            <div class="cat-item" :class="{ active: currentCategory === '水果' }" @click="handleCategoryChange('水果')">
              <span>新鲜水果</span>
              <el-icon><ArrowRight /></el-icon>
            </div>
            <div class="cat-item" :class="{ active: currentCategory === '蔬菜' }" @click="handleCategoryChange('蔬菜')">
              <span>时令蔬菜</span>
              <el-icon><ArrowRight /></el-icon>
            </div>
            <div class="cat-item" @click="$router.push('/booking')">
              <span>果园预约</span>
              <el-icon><ArrowRight /></el-icon>
            </div>
             <div class="cat-item" @click="$router.push('/profile')">
              <span>会员专享</span>
              <el-icon><ArrowRight /></el-icon>
            </div>
          </div>
          
          <!-- 右侧轮播图 -->
          <div class="banner-wrapper">
             <el-carousel height="380px" trigger="click">
              <el-carousel-item v-for="(activity, index) in activities" :key="activity.id">
                <div class="banner-item" :class="'bg-pattern-' + (index % 4)">
                  <div class="banner-content">
                    <h3>{{ activity.title }}</h3>
                    <p>{{ activity.content }}</p>
                    <div class="banner-tag" v-if="activity.discountRate && activity.discountRate < 1">
                      限时 {{ (activity.discountRate * 10).toFixed(1) }} 折
                    </div>
                    <el-button type="primary" size="large" round class="banner-btn" @click="$router.push('/booking')">立即查看</el-button>
                  </div>
                  <div class="banner-decoration">
                     <!-- 装饰圆圈 -->
                     <div class="circle c1"></div>
                     <div class="circle c2"></div>
                  </div>
                </div>
              </el-carousel-item>
              <!-- 默认 Banner -->
              <el-carousel-item v-if="activities.length === 0">
                 <div class="banner-item bg-default">
                    <div class="banner-content">
                      <h3>欢迎来到乡村果园</h3>
                      <p>生态种植，绿色健康，体验亲手采摘的乐趣</p>
                      <el-button type="primary" size="large" round class="banner-btn" @click="$router.push('/booking')">立即预约</el-button>
                    </div>
                 </div>
              </el-carousel-item>
            </el-carousel>
          </div>
        </div>

        <!-- 快捷入口 -->
        <div class="quick-nav">
          <div class="nav-item" @click="$router.push('/booking')">
            <div class="icon-box c1"><el-icon><Calendar /></el-icon></div>
            <span>预约采摘</span>
          </div>
          <div class="nav-item" @click="scrollToSection('fruits')">
            <div class="icon-box c2"><el-icon><Food /></el-icon></div>
            <span>新鲜水果</span>
          </div>
          <div class="nav-item" @click="scrollToSection('orchard')">
            <div class="icon-box c3"><el-icon><Location /></el-icon></div>
            <span>果园位置</span>
          </div>
          <div class="nav-item" @click="$router.push('/profile')">
            <div class="icon-box c4"><el-icon><UserFilled /></el-icon></div>
            <span>会员中心</span>
          </div>
        </div>

        <!-- 优惠券领取专区 -->
        <div class="floor-section" id="coupons">
          <div class="floor-header">
            <h2 class="floor-title">
              <el-icon class="icon"><Ticket /></el-icon>
              优惠券领取
              <span class="subtitle">Coupons</span>
            </h2>
            <div class="more-link" @click="$router.push('/my-coupons')">
              我的优惠券 <el-icon><ArrowRight /></el-icon>
            </div>
          </div>
          
          <div class="coupon-list" v-loading="couponLoading">
            <div
              class="coupon-card"
              v-for="coupon in claimableCoupons"
              :key="coupon.id"
              :class="{ claimed: coupon.claimed }"
            >
              <div class="coupon-left">
                <div class="coupon-value">
                  <span class="symbol" v-if="coupon.type === 1 && coupon.amount">¥</span>
                  <span class="amount">{{
                    coupon.type === 1
                      ? (coupon.amount && coupon.minOrderAmount
                          ? `满${coupon.minOrderAmount}减${coupon.amount}元`
                          : '无门槛')
                      : (coupon.discount
                          ? (coupon.discount < 1
                              ? (coupon.discount * 10).toFixed(1) + '折'
                              : coupon.discount + '折')
                          : '-')
                  }}</span>
                </div>
                <div class="coupon-condition">{{
                  coupon.minOrderAmount && coupon.minOrderAmount > 0
                    ? `满${coupon.minOrderAmount}可用`
                    : '无门槛'
                }}</div>
              </div>
              <div class="coupon-right">
                <div class="coupon-name">{{ coupon.name }}</div>
                <div class="coupon-time">
                  <el-icon><Clock /></el-icon>
                  {{ formatDate(coupon.endTime) }} 到期
                </div>
                <div class="coupon-stock">剩余 {{ coupon.remainingCount }} 张</div>
              </div>
              <div class="coupon-action">
                <el-button
                  v-if="!coupon.claimed"
                  type="danger"
                  size="small"
                  @click="handleClaimCoupon(coupon)"
                  :loading="claimingCouponId === coupon.id"
                >
                  立即领取
                </el-button>
                <el-button v-else type="info" size="small" disabled>已领取</el-button>
              </div>
            </div>
            
            <el-empty v-if="claimableCoupons.length === 0" description="暂无可领取的优惠券" />
          </div>
        </div>

        <!-- 推荐专区：如果没选分类则显示 -->
        <div class="floor-section" id="recommend" v-if="!currentCategory && recommendFruits.length > 0">
           <div class="floor-header">
            <h2 class="floor-title">
              <el-icon class="icon"><Trophy /></el-icon>
              店长推荐
              <span class="subtitle">Recommended</span>
            </h2>
          </div>
          <div class="fruit-list-grid">
            <div class="fruit-item" v-for="fruit in recommendFruits" :key="fruit.id" @click="$router.push(`/fruit/${fruit.id}`)">
              <div class="f-img">
                 <img :src="fruit.imageUrl || getPlaceholderImg(fruit.name)" :alt="fruit.name">
                 <div class="f-tag hot">推荐</div>
              </div>
              <div class="f-info">
                <h3 class="f-name">{{ fruit.name }}</h3>
                <p class="f-desc">{{ fruit.description || '优选品质，值得信赖' }}</p>
                <div class="f-bottom">
                  <div class="f-price">
                    <span class="currency">¥</span>
                    <span class="num">{{ fruit.price }}</span>
                    <span class="unit">/{{ fruit.unit || '斤' }}</span>
                  </div>
                  <el-button type="danger" circle size="small" icon="Plus" @click.stop="$router.push('/booking')"></el-button>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 楼层1: 商品列表 -->
        <div class="floor-section" id="fruits">
          <div class="floor-header">
            <h2 class="floor-title">
              <el-icon class="icon" v-if="currentCategory === '蔬菜'"><Food /></el-icon>
              <el-icon class="icon" v-else-if="currentCategory === '水果'"><Apple /></el-icon>
              <el-icon class="icon" v-else><Goods /></el-icon>
              {{ currentCategory ? (currentCategory === '水果' ? '当季鲜果' : (currentCategory === '蔬菜' ? '时令蔬菜' : '全部商品')) : '全部商品' }}
              <span class="subtitle">{{ currentCategory ? (currentCategory === '水果' ? 'Fresh Fruits' : (currentCategory === '蔬菜' ? 'Seasonal Vegetables' : 'All Products')) : 'All Products' }}</span>
            </h2>
          </div>
          
          <div class="fruit-list-grid">
            <div class="fruit-item" v-for="fruit in fruits" :key="fruit.id" @click="$router.push(`/fruit/${fruit.id}`)">
              <div class="f-img">
                <img :src="fruit.imageUrl || getPlaceholderImg(fruit.name)" :alt="fruit.name">
                <div class="f-season" v-if="fruit.season">{{ fruit.season }}</div>
              </div>
              <div class="f-info">
                <h3 class="f-name">{{ fruit.name }}</h3>
                <p class="f-desc">{{ fruit.description || '口感极佳，汁多味甜' }}</p>
                <div class="f-stock" v-if="fruit.stock < 100">仅剩 {{ fruit.stock }} {{ fruit.unit || '斤' }}</div>
                <div class="f-bottom">
                  <div class="f-price">
                    <span class="currency">¥</span>
                    <span class="num">{{ fruit.price }}</span>
                    <span class="unit">/{{ fruit.unit || '斤' }}</span>
                  </div>
                  <el-button type="primary" circle size="small" icon="Plus" @click.stop="$router.push('/booking')"></el-button>
                </div>
              </div>
            </div>
            
            <el-empty v-if="fruits.length === 0" description="暂无水果数据" style="grid-column: 1/-1;" />
          </div>
          
           <!-- 分页 -->
           <div class="pagination-wrapper" v-if="total > 0">
             <el-pagination
               background
               layout="prev, pager, next"
               :total="total"
               :page-size="pageSize"
               v-model:current-page="currentPage"
               @current-change="handleCurrentChange"
             />
           </div>
        </div>

        <!-- 楼层2: 果园介绍 -->
        <div class="floor-section" id="orchard" v-if="orchard">
           <div class="floor-header">
            <h2 class="floor-title">
              <el-icon class="icon"><House /></el-icon>
              走进果园
              <span class="subtitle">About Orchard</span>
            </h2>
          </div>
          <div class="orchard-display">
             <div class="orchard-main-info">
               <h3>{{ orchard.name }}</h3>
               <p class="o-address"><el-icon><LocationInformation /></el-icon> {{ orchard.address }}</p>
               <p class="o-desc">{{ orchard.description }}</p>
               <div class="o-tags">
                 <el-tag effect="light" type="success">生态种植</el-tag>
                 <el-tag effect="light" type="warning">免费停车</el-tag>
                 <el-tag effect="light" type="primary">亲子活动</el-tag>
               </div>
             </div>
             <div class="orchard-side-info">
                <div class="info-block">
                  <label>营业时间</label>
                  <span>{{ orchard.openTime }}</span>
                </div>
                <div class="info-block">
                  <label>联系电话</label>
                  <span>{{ orchard.phone }}</span>
                </div>
                 <div class="info-block">
                  <label>交通指南</label>
                  <span>{{ orchard.trafficGuide || '暂无信息' }}</span>
                </div>
                <div class="info-block" v-if="orchard.notice">
                  <label>温馨提示</label>
                  <span>{{ orchard.notice }}</span>
                </div>
             </div>
          </div>
        </div>

      </div>
    </div>

    <!-- 底部 -->
    <div class="site-footer">
      <div class="container">
        <p>&copy; 2026 乡村果园采摘系统 | 绿色 • 生态 • 健康</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getHomeData, getClientFruitList, getClaimableCoupons, claimCoupon } from '../../api/client'
import { useUserStore } from '../../store/user'
import { ElMessage } from 'element-plus'
import {
  Search, List, User, ArrowRight, Calendar,
  Food, Location, UserFilled, Refresh, Plus, LocationInformation,
  Trophy, Apple, Goods, House, Ticket, Clock
} from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()
const userInfo = ref({ name: '游客' })
const orchard = ref(null)
const activities = ref([])
const fruits = ref([])
const recommendFruits = ref([])
const searchQuery = ref('')
const currentCategory = ref('')

// 分页相关
const currentPage = ref(1)
const pageSize = ref(8)
const total = ref(0)

// 优惠券相关
const claimableCoupons = ref([])
const couponLoading = ref(false)
const claimingCouponId = ref(null)

// 格式化日期
const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}

// 加载可领取优惠券
const loadClaimableCoupons = async () => {
  couponLoading.value = true
  try {
    const userId = userStore.userInfo?.id
    const res = await getClaimableCoupons(userId)
    if (res.code === 20000) {
      claimableCoupons.value = res.data.map(coupon => ({
        ...coupon,
        claimed: coupon.claimed || false,
        remainingCount: coupon.totalCount - coupon.usedCount
      })) || []
    }
  } catch (error) {
    console.error('获取优惠券失败:', error)
  } finally {
    couponLoading.value = false
  }
}

// 领取优惠券
const handleClaimCoupon = async (coupon) => {
  if (!userStore.token || !userStore.userInfo?.id) {
    ElMessage.warning('请先登录后再领取优惠券')
    router.push('/user-login')
    return
  }
  
  claimingCouponId.value = coupon.id
  try {
    const res = await claimCoupon({
      userId: userStore.userInfo.id,
      couponId: coupon.id
    })
    if (res.code === 20000) {
      ElMessage.success('领取成功！')
      // 更新优惠券状态
      coupon.claimed = true
      coupon.remainingCount = coupon.remainingCount - 1
    } else {
      ElMessage.error(res.message || '领取失败')
    }
  } catch (error) {
    console.error('领取优惠券失败:', error)
    ElMessage.error('领取失败，请稍后重试')
  } finally {
    claimingCouponId.value = null
  }
}

const fetchFruitList = async () => {
  const params = {
    current: currentPage.value,
    size: pageSize.value,
    name: searchQuery.value,
    category: currentCategory.value // 传递分类参数
  }
  console.log('请求参数:', params)
  try {
    const res = await getClientFruitList(params)
    console.log('响应数据:', res)
    if (res.code === 20000) {
      fruits.value = res.data.records
      total.value = res.data.total
    }
  } catch (error) {
    console.error('获取商品列表失败:', error)
  }
}

const handleSearch = () => {
  console.log('搜索关键词:', searchQuery.value)
  currentPage.value = 1
  fetchFruitList()
}

const handleCategoryChange = (category) => {
  currentCategory.value = category
  currentPage.value = 1
  fetchFruitList()
  scrollToSection('fruits')
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  fetchFruitList()
}

const scrollToSection = (id) => {
  const element = document.getElementById(id)
  if (element) {
    element.scrollIntoView({ behavior: 'smooth', block: 'start' })
  }
}

const getPlaceholderImg = (name) => {
  // 简单的占位图逻辑，实际可替换为更复杂的图片服务
  return `https://dummyimage.com/300x300/f0f2f5/999999&text=${name || 'Fruit'}`
}

onMounted(async () => {
  // 获取用户信息
  if (userStore.token) {
    userInfo.value = userStore.userInfo || { name: '用户' }
  }

  // 获取首页聚合数据
  try {
    const res = await getHomeData()
    if (res.code === 20000) {
      orchard.value = res.data.orchard
      activities.value = res.data.activities || []
      // 模拟推荐数据 (通常后端会返回，这里暂时取水果列表的前4个作为模拟，或者如果后端返回了fruits可以直接用)
      if (res.data.fruits) {
        recommendFruits.value = res.data.fruits
      }
    }
  } catch (error) {
    console.error('获取首页数据失败:', error)
  }

  // 获取分页水果列表
  fetchFruitList()
  
  // 获取可领取优惠券
  loadClaimableCoupons()
})

const handleProfileClick = () => {
  if (userStore.token) {
    router.push('/profile')
  } else {
    router.push('/user-login')
  }
}
</script>

<style scoped>
.home-container {
  min-height: 100vh;
  background-color: #f5f5f5;
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 15px;
}

/* 顶部 Header */
.site-header {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
  position: sticky;
  top: 0;
  z-index: 100;
  height: 70px;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 100%;
}

.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 5px 0;
  background: none;
  border: none;
}

.logo-text {
  font-size: 24px;
  font-weight: bold;
  color: #ff6b00;
  line-height: 1;
  letter-spacing: 1px;
}

.search-bar {
  flex: 1;
  max-width: 500px;
  margin: 0 40px;
}

.search-input :deep(.el-input__wrapper) {
  border-radius: 20px 0 0 20px;
  box-shadow: none;
  border: 2px solid #ff6b00;
}

.search-input :deep(.el-input-group__append) {
  border-radius: 0 20px 20px 0;
  background-color: #ff6b00;
  border: 2px solid #ff6b00;
  border-left: 0;
  color: white;
}

.search-input :deep(.el-button) {
  color: white;
}

.user-actions {
  display: flex;
  gap: 20px;
}

.action-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  cursor: pointer;
  color: #666;
  font-size: 12px;
  transition: color 0.3s;
}

.action-item .el-icon {
  font-size: 20px;
  margin-bottom: 2px;
}

.action-item:hover {
  color: #ff6b00;
}

/* 主内容区 */
.main-content {
  padding: 20px 0 40px;
}

/* Hero Section */
.hero-section {
  display: flex;
  gap: 15px;
  margin-bottom: 20px;
  height: 380px;
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0,0,0,0.05);
}

.category-menu {
  width: 200px;
  background: #2b3137;
  color: #fff;
  padding: 10px 0;
  display: flex;
  flex-direction: column;
  flex-shrink: 0;
}

.cat-item {
  padding: 0 20px;
  height: 45px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  cursor: pointer;
  transition: background 0.3s;
  font-size: 14px;
}

.cat-item:hover, .cat-item.active {
  background: #ff6b00;
}

.banner-wrapper {
  flex: 1;
  overflow: hidden;
}

.banner-item {
  height: 100%;
  display: flex;
  align-items: center;
  padding: 0 60px;
  position: relative;
  overflow: hidden;
  color: white;
}

.banner-content {
  position: relative;
  z-index: 2;
  max-width: 60%;
}

.banner-content h3 {
  font-size: 32px;
  margin: 0 0 15px;
  font-weight: 800;
}

.banner-content p {
  font-size: 16px;
  margin: 0 0 20px;
  opacity: 0.9;
}

.banner-tag {
  display: inline-block;
  background: rgba(255,255,255,0.2);
  border: 1px solid rgba(255,255,255,0.5);
  padding: 4px 10px;
  border-radius: 4px;
  margin-bottom: 20px;
  backdrop-filter: blur(5px);
}

.banner-btn {
  padding-left: 30px;
  padding-right: 30px;
  font-weight: bold;
}

.banner-decoration {
  position: absolute;
  top: 0;
  right: 0;
  bottom: 0;
  width: 50%;
  z-index: 1;
}

/* 预设几种背景 */
.bg-pattern-0 { background: linear-gradient(135deg, #ff9a9e 0%, #fecfef 99%, #fecfef 100%); color: #4a4a4a; }
.bg-pattern-0 .banner-tag { border-color: #4a4a4a; color: #4a4a4a; background: rgba(0,0,0,0.05); }
.bg-pattern-1 { background: linear-gradient(120deg, #84fab0 0%, #8fd3f4 100%); color: #333; }
.bg-pattern-2 { background: linear-gradient(120deg, #f093fb 0%, #f5576c 100%); }
.bg-pattern-3 { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.bg-default   { background: linear-gradient(to right, #4facfe 0%, #00f2fe 100%); }

/* 快捷入口 */
.quick-nav {
  display: flex;
  background: white;
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 30px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.03);
  justify-content: space-around;
}

.nav-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  transition: transform 0.2s;
}

.nav-item:hover {
  transform: translateY(-3px);
}

.icon-box {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  color: white;
}

.icon-box.c1 { background: linear-gradient(135deg, #FF9D6C, #FF6B00); }
.icon-box.c2 { background: linear-gradient(135deg, #85E86E, #4CAF50); }
.icon-box.c3 { background: linear-gradient(135deg, #74C0FC, #228BE6); }
.icon-box.c4 { background: linear-gradient(135deg, #FCC419, #FAB005); }

/* 楼层样式 */
.floor-section {
  margin-bottom: 30px;
}

.floor-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  border-bottom: 2px solid #ff6b00;
  padding-bottom: 10px;
}

.floor-title {
  font-size: 22px;
  font-weight: 700;
  color: #333;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 10px;
}

.floor-title .subtitle {
  font-size: 14px;
  font-weight: normal;
  color: #999;
  margin-left: 5px;
  text-transform: uppercase;
}

.more-link {
  color: #666;
  font-size: 14px;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 5px;
}

.more-link:hover {
  color: #ff6b00;
}

/* 水果列表网格 */
.fruit-list-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.fruit-item {
  background: white;
  border-radius: 8px;
  overflow: hidden;
  border: 1px solid #f0f0f0;
  transition: all 0.3s;
  cursor: pointer;
}

.fruit-item:hover {
  box-shadow: 0 8px 20px rgba(0,0,0,0.08);
  transform: translateY(-2px);
  border-color: #ffe0b2;
}

.f-img {
  height: 200px;
  background: #f9f9f9;
  position: relative;
  overflow: hidden;
}

.f-img img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s;
}

.fruit-item:hover .f-img img {
  transform: scale(1.05);
}

.f-season, .f-tag {
  position: absolute;
  top: 10px;
  left: 10px;
  background: rgba(0,0,0,0.6);
  color: white;
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 4px;
}

.f-tag.hot {
  background: #ff4400;
}

.f-info {
  padding: 15px;
}

.f-name {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin: 0 0 5px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.f-desc {
  font-size: 13px;
  color: #999;
  margin: 0 0 10px;
  height: 20px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.f-stock {
  font-size: 12px;
  color: #e6a23c;
  margin-bottom: 8px;
}

.f-bottom {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.f-price {
  color: #ff4400;
  font-weight: bold;
}

.f-price .currency { font-size: 14px; }
.f-price .num { font-size: 20px; }
.f-price .unit { font-size: 12px; color: #999; font-weight: normal; margin-left: 2px; }

/* 分页 */
.pagination-wrapper {
  margin-top: 30px;
  display: flex;
  justify-content: center;
}

/* 果园介绍卡片 */
.orchard-display {
  background: white;
  border-radius: 12px;
  padding: 30px;
  display: flex;
  gap: 40px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.03);
}

.orchard-main-info {
  flex: 3;
}

.orchard-main-info h3 {
  font-size: 24px;
  margin: 0 0 15px;
  color: #333;
}

.o-address {
  color: #666;
  display: flex;
  align-items: center;
  gap: 5px;
  margin-bottom: 20px;
}

.o-desc {
  color: #555;
  line-height: 1.8;
  margin-bottom: 20px;
}

.o-tags {
  display: flex;
  gap: 10px;
}

.orchard-side-info {
  flex: 2;
  background: #fcfcfc;
  padding: 20px;
  border-radius: 8px;
  border: 1px solid #eee;
}

.info-block {
  margin-bottom: 15px;
  display: flex;
  flex-direction: column;
}

.info-block label {
  font-size: 13px;
  color: #999;
  margin-bottom: 5px;
}

.info-block span {
  font-size: 15px;
  color: #333;
  font-weight: 500;
}

/* 优惠券列表 */
.coupon-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 24px;
  margin-top: 16px;
}

.coupon-card {
  background: white;
  border-radius: 16px;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  position: relative;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  border: none;
  transition: all 0.3s ease;
  height: 100%;
}

.coupon-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 25px rgba(255, 107, 0, 0.15);
}

.coupon-left {
  background: linear-gradient(135deg, #ff9a00 0%, #ff6b00 100%);
  padding: 20px 16px;
  color: white;
  text-align: center;
  flex: 0 0 auto;
}

.coupon-value {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.coupon-value .symbol {
  font-size: 16px;
  margin-right: 4px;
}

.coupon-value .amount {
  font-size: 24px;
  font-weight: 700;
  line-height: 1.2;
}

.coupon-condition {
  font-size: 12px;
  margin-top: 8px;
  opacity: 0.9;
  text-align: center;
  font-weight: 500;
}

.coupon-right {
  flex: 1;
  padding: 20px 16px 16px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.coupon-name {
  font-size: 16px;
  font-weight: 700;
  color: #333;
  margin-bottom: 10px;
  line-height: 1.3;
}

.coupon-time, .coupon-stock {
  font-size: 12px;
  color: #666;
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 8px;
}

.coupon-action {
  position: absolute;
  top: 16px;
  right: 16px;
}

.coupon-card.claimed {
  opacity: 0.8;
  border: 1px solid #eee;
}

.coupon-card.claimed .coupon-left {
  background: #f0f0f0;
  color: #666;
}

.coupon-card.claimed .coupon-name {
  color: #666;
}

.coupon-card.claimed .coupon-time,
.coupon-card.claimed .coupon-stock {
  color: #999;
}

.coupon-card.claimed .coupon-action button {
  opacity: 0.8;
}

/* 底部 Footer */
.site-footer {
  background: #333;
  color: #999;
  padding: 40px 0;
  text-align: center;
  margin-top: 50px;
}

/* 响应式调整 */
@media (max-width: 992px) {
  .fruit-list-grid { grid-template-columns: repeat(3, 1fr); }
  .category-menu { display: none; }
  .hero-section { height: auto; flex-direction: column; }
  .coupon-list { grid-template-columns: repeat(auto-fill, minmax(240px, 1fr)); gap: 16px; }
}

@media (max-width: 768px) {
  .header-content { flex-direction: column; gap: 15px; padding: 15px 0; height: auto; }
  .site-header { height: auto; position: relative; }
  .search-bar { margin: 0; width: 100%; max-width: none; }
  .fruit-list-grid { grid-template-columns: repeat(2, 1fr); }
  .orchard-display { flex-direction: column; gap: 20px; }
  .quick-nav { flex-wrap: wrap; gap: 20px; }
  .nav-item { width: 45%; }
  .coupon-list { grid-template-columns: 1fr; gap: 16px; }
  .coupon-card { flex-direction: column; }
  .coupon-left { width: 100%; padding: 16px; }
  .coupon-value .amount { font-size: 22px; }
  .coupon-action { position: relative; top: 0; right: 0; margin-top: 12px; text-align: center; }
  .coupon-right { padding: 16px 16px 12px; }
}
</style>
