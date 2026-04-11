<template>
  <div class="detail-container">
    <!-- 顶部导航栏 -->
    <div class="site-header">
      <div class="container header-content">
        <div class="left-action" @click="$router.back()">
          <el-icon><ArrowLeft /></el-icon>
          <span>返回</span>
        </div>
        <div class="page-title">商品详情</div>
        <div class="right-placeholder"></div>
      </div>
    </div>

    <!-- 主要内容 -->
    <div class="main-content">
      <div class="container" v-loading="loading">
        <div class="product-card" v-if="fruit">
          <div class="product-layout">
            <!-- 左侧图片 -->
            <div class="product-gallery">
              <div class="main-image">
                <img :src="fruit.imageUrl || getPlaceholderImg(fruit.name)" :alt="fruit.name">
              </div>
            </div>

            <!-- 右侧信息 -->
            <div class="product-info">
              <h1 class="product-title">{{ fruit.name }}</h1>
              <div class="product-tags">
                <el-tag effect="dark" type="success" v-if="fruit.category">{{ fruit.category }}</el-tag>
                <el-tag effect="plain" type="info" v-if="fruit.season">{{ fruit.season }}</el-tag>
              </div>
              
              <div class="product-desc">
                {{ fruit.description || '暂无描述' }}
              </div>

              <div class="price-section">
                <div class="current-price">
                  <span class="currency">¥</span>
                  <span class="amount">{{ fruit.price }}</span>
                  <span class="unit">/ {{ fruit.unit || '斤' }}</span>
                </div>
                <div class="stock-status" :class="{ 'in-stock': fruit.stock > 0, 'out-of-stock': fruit.stock <= 0 }">
                  <el-icon v-if="fruit.stock > 0"><CircleCheck /></el-icon>
                  <el-icon v-else><Warning /></el-icon>
                  {{ fruit.stock > 0 ? `库存充足 (剩${fruit.stock}${fruit.unit})` : '暂时缺货' }}
                </div>
              </div>

              <div class="action-section">
                <el-button type="primary" size="large" class="book-btn" @click="handleBooking" :disabled="fruit.stock <= 0">
                  <el-icon><Calendar /></el-icon> 立即预约采摘
                </el-button>
                <el-button size="large" class="contact-btn" @click="handleContact">
                  <el-icon><Service /></el-icon> 联系客服
                </el-button>
              </div>

              <!-- 其他信息 -->
              <div class="meta-info">
                <div class="meta-item">
                  <span class="label">品种：</span>
                  <span class="value">{{ fruit.variety || '常规' }}</span>
                </div>
                <div class="meta-item">
                  <span class="label">产地：</span>
                  <span class="value">自营果园</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <el-empty v-else-if="!loading" description="未找到商品信息" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getClientFruitDetail } from '../../api/client'
import { ArrowLeft, Calendar, Service, CircleCheck, Warning } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const fruitId = route.params.id
const loading = ref(false)
const fruit = ref(null)

const getPlaceholderImg = (name) => {
  return `https://dummyimage.com/500x500/f0f2f5/999999&text=${name || 'Fruit'}`
}

const fetchFruitDetail = async () => {
  if (!fruitId) return
  loading.value = true
  try {
    const res = await getClientFruitDetail(fruitId)
    if (res.code === 20000) {
      fruit.value = res.data
    } else {
      ElMessage.error(res.message || '获取商品详情失败')
    }
  } catch (error) {
    console.error(error)
    ElMessage.error('系统繁忙，请稍后再试')
  } finally {
    loading.value = false
  }
}

const handleBooking = () => {
  // 跳转到预约页面，可以携带商品ID预选
  router.push({
    path: '/booking',
    query: { fruitId: fruit.id }
  })
}

const handleContact = () => {
  ElMessage.info('客服电话：13800138000')
}

onMounted(() => {
  fetchFruitDetail()
})
</script>

<style scoped>
.detail-container {
  min-height: 100vh;
  background-color: #f5f5f5;
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif;
}

.site-header {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
  position: sticky;
  top: 0;
  z-index: 100;
  height: 60px;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 100%;
}

.left-action {
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 16px;
  color: #606266;
}

.page-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.right-placeholder {
  width: 60px; /* Balance the layout */
}

.main-content {
  padding: 30px 0;
}

.container {
  max-width: 1000px;
  margin: 0 auto;
  padding: 0 15px;
}

.product-card {
  background: #fff;
  border-radius: 12px;
  padding: 30px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.05);
}

.product-layout {
  display: flex;
  gap: 40px;
}

.product-gallery {
  flex: 0 0 400px;
}

.main-image {
  width: 100%;
  aspect-ratio: 1;
  border-radius: 8px;
  overflow: hidden;
  border: 1px solid #eee;
}

.main-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.product-info {
  flex: 1;
}

.product-title {
  margin: 0 0 15px;
  font-size: 28px;
  color: #303133;
}

.product-tags {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
}

.product-desc {
  font-size: 15px;
  color: #606266;
  line-height: 1.6;
  margin-bottom: 25px;
  background: #f9f9f9;
  padding: 15px;
  border-radius: 8px;
}

.price-section {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  margin-bottom: 30px;
  border-bottom: 1px solid #eee;
  padding-bottom: 20px;
}

.current-price {
  color: #f56c6c;
}

.currency {
  font-size: 20px;
  font-weight: bold;
}

.amount {
  font-size: 36px;
  font-weight: bold;
  line-height: 1;
}

.unit {
  font-size: 14px;
  color: #909399;
  margin-left: 2px;
}

.stock-status {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 14px;
}

.in-stock {
  color: #67c23a;
}

.out-of-stock {
  color: #f56c6c;
}

.action-section {
  display: flex;
  gap: 15px;
  margin-bottom: 30px;
}

.book-btn {
  flex: 1;
  font-weight: bold;
}

.contact-btn {
  width: 120px;
}

.meta-info {
  border-top: 1px solid #eee;
  padding-top: 20px;
}

.meta-item {
  margin-bottom: 10px;
  font-size: 14px;
}

.label {
  color: #909399;
  width: 60px;
  display: inline-block;
}

.value {
  color: #303133;
}

@media (max-width: 768px) {
  .product-layout {
    flex-direction: column;
  }
  
  .product-gallery {
    flex: auto;
  }
  
  .action-section {
    position: fixed;
    bottom: 0;
    left: 0;
    right: 0;
    background: #fff;
    padding: 10px 15px;
    margin: 0;
    box-shadow: 0 -2px 10px rgba(0,0,0,0.05);
    z-index: 100;
  }
  
  .container {
    padding-bottom: 60px;
  }
}
</style>