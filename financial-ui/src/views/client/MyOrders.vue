<template>
  <div class="orders-container">
    <!-- 顶部导航 -->
    <div class="page-header">
      <div class="header-content container">
        <el-button link class="back-btn" @click="$router.go(-1)">
           <el-icon><ArrowLeft /></el-icon> 返回
        </el-button>
        <h1>我的订单</h1>
        <div class="placeholder"></div>
      </div>
    </div>

    <div class="main-content container">
      <!-- 订单状态筛选 -->
      <div class="status-tabs">
        <div 
          class="tab-item" 
          :class="{ active: activeStatus === null }"
          @click="activeStatus = null"
        >
          全部
        </div>
        <div 
          class="tab-item" 
          :class="{ active: activeStatus === 0 }"
          @click="activeStatus = 0"
        >
          待支付
        </div>
        <div 
          class="tab-item" 
          :class="{ active: activeStatus === 1 }"
          @click="activeStatus = 1"
        >
          待确认
        </div>
        <div 
          class="tab-item" 
          :class="{ active: activeStatus === 2 }"
          @click="activeStatus = 2"
        >
          已确认
        </div>
        <div 
          class="tab-item" 
          :class="{ active: activeStatus === 3 }"
          @click="activeStatus = 3"
        >
          已完成
        </div>
      </div>

      <!-- 订单列表 -->
      <div class="order-list" v-loading="loading">
        <div class="order-card" v-for="order in orders" :key="order.id">
          <div class="card-header">
            <div class="order-no">
              <el-icon><Document /></el-icon>
              <span>订单号：{{ order.orderNo }}</span>
            </div>
            <div class="order-status" :class="'status-' + order.status">
              {{ getStatusText(order.status) }}
            </div>
          </div>
          
          <div class="card-body">
            <div class="order-info">
              <div class="info-row">
                <span class="label"><el-icon><Calendar /></el-icon> 采摘日期</span>
                <span class="value">{{ order.pickingDate }}</span>
              </div>
              <div class="info-row">
                <span class="label"><el-icon><User /></el-icon> 采摘人数</span>
                <span class="value">{{ order.persons }}人</span>
              </div>
              <div class="info-row">
                <span class="label"><el-icon><Phone /></el-icon> 联系人</span>
                <span class="value">{{ order.contactName }}</span>
              </div>
              <div class="info-row" v-if="order.remark">
                <span class="label"><el-icon><ChatDotRound /></el-icon> 备注</span>
                <span class="value remark">{{ order.remark }}</span>
              </div>
            </div>
            
            <div class="order-amount">
              <div class="amount-label">订单金额</div>
              <div class="amount-value">¥{{ order.totalAmount }}</div>
              <div class="paid-amount" v-if="order.paidAmount">
                已付：¥{{ order.paidAmount }}
              </div>
            </div>
          </div>
          
          <div class="card-footer">
            <el-button 
              size="small" 
              @click="handleCancel(order)" 
              v-if="order.status === 0 || order.status === 1"
              class="btn-cancel"
            >
              取消订单
            </el-button>
            <el-button 
              type="primary" 
              size="small" 
              @click="handlePay(order)" 
              v-if="order.status === 0"
              class="btn-pay"
            >
              立即支付
            </el-button>
            <el-button
              type="primary"
              size="small"
              @click="handleComment(order)"
              v-if="order.status === 3 && !order.hasComment"
              class="btn-comment"
            >
              评价订单
            </el-button>
            <el-button
              size="small"
              disabled
              v-if="order.status === 3 && order.hasComment"
              class="btn-commented"
            >
              <el-icon><CircleCheck /></el-icon> 已评价
            </el-button>
            <el-button 
              size="small" 
              @click="handleDelete(order)"
              v-if="order.status === 4"
              class="btn-delete"
            >
              删除订单
            </el-button>
          </div>
        </div>

        <!-- 空状态 -->
        <div class="empty-state" v-if="orders.length === 0 && !loading">
          <div class="empty-icon">
            <el-icon><Box /></el-icon>
          </div>
          <p>暂无订单</p>
          <el-button type="primary" @click="$router.push('/booking')">去预约</el-button>
        </div>
      </div>
      
      <!-- 分页 -->
      <div class="pagination-wrapper" v-if="pagination.total > 0">
        <el-pagination
          background
          layout="prev, pager, next"
          :total="pagination.total"
          :page-size="pagination.size"
          v-model:current-page="pagination.current"
          @current-change="loadOrders"
        />
      </div>
    </div>

    <!-- 评价对话框 -->
    <el-dialog
      v-model="commentDialogVisible"
      title="订单评价"
      width="500px"
      :close-on-click-modal="false"
      class="comment-dialog"
    >
      <div class="comment-form">
        <div class="form-item">
          <div class="item-label">订单信息</div>
          <div class="order-brief" v-if="currentOrder">
            <span class="order-no-text">{{ currentOrder.orderNo }}</span>
            <span class="order-date">{{ currentOrder.pickingDate }}</span>
          </div>
        </div>
        
        <div class="form-item">
          <div class="item-label">评分</div>
          <el-rate
            v-model="commentForm.rating"
            :colors="['#ff9800', '#ff6b00', '#ff4500']"
            :texts="['差评', '一般', '还行', '满意', '非常满意']"
            show-text
            size="large"
          />
        </div>
        
        <div class="form-item">
          <div class="item-label">评价内容</div>
          <el-input
            v-model="commentForm.content"
            type="textarea"
            :rows="4"
            placeholder="请分享您的采摘体验，您的评价将帮助其他用户~"
            maxlength="500"
            show-word-limit
          />
        </div>
        
        <div class="quick-tags">
          <span class="tag-title">快捷评价：</span>
          <el-tag
            v-for="tag in quickTags"
            :key="tag"
            class="quick-tag"
            @click="addQuickTag(tag)"
          >
            {{ tag }}
          </el-tag>
        </div>
      </div>
      
      <template #footer>
        <el-button @click="commentDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitComment" :loading="submitting">
          提交评价
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, watch, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import { getMyOrders, payOrder, submitComment as submitCommentApi, cancelOrder } from '../../api/client'
import { useUserStore } from '../../store/user'
import {
  ArrowLeft, Document, Calendar, User, Phone,
  ChatDotRound, Box, CircleCheck, Star
} from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const activeStatus = ref(null)
const orders = ref([])
const pagination = ref({
  current: 1,
  size: 10,
  total: 0
})

// 从路由查询参数中获取状态筛选
const route = useRouter()
const statusParam = route.currentRoute.value.query.status
if (statusParam !== undefined) {
  activeStatus.value = parseInt(statusParam)
}

// 评价相关
const commentDialogVisible = ref(false)
const currentOrder = ref(null)
const submitting = ref(false)
const commentForm = reactive({
  rating: 5,
  content: ''
})
const quickTags = ['环境优美', '水果新鲜', '服务热情', '价格实惠', '交通便利', '体验很棒']

const getStatusText = (status) => {
  const statusMap = {
    0: '待支付',
    1: '待确认',
    2: '已确认',
    3: '已完成',
    4: '已取消',
    5: '退款中',
    6: '已退款'
  }
  return statusMap[status] || '未知'
}

const loadOrders = async () => {
  loading.value = true
  try {
    const params = {
      userId: userStore.userInfo?.id || 1,
      current: pagination.value.current,
      size: pagination.value.size
    }
    if (activeStatus.value !== null) {
      params.status = activeStatus.value
    }
    
    const res = await getMyOrders(params)
    if (res.code === 20000) {
      orders.value = res.data.records || []
      pagination.value.total = res.data.total || 0
    }
  } catch (error) {
    ElMessage.error('获取订单列表失败')
  } finally {
    loading.value = false
  }
}

const handlePay = async (order) => {
  try {
    await ElMessageBox.confirm('确认支付该订单吗？\n(模拟支付，不会实际扣款)', '支付确认', {
      confirmButtonText: '立即支付',
      cancelButtonText: '取消',
      type: 'info'
    })
    
    loading.value = true
    const res = await payOrder({ orderId: order.id })
    if (res.code === 20000) {
      ElMessage.success('支付成功！')
      loadOrders() // 刷新列表
    } else {
      ElMessage.error(res.message || '支付失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
      ElMessage.error('系统繁忙，请稍后再试')
    }
  } finally {
    loading.value = false
  }
}

const handleCancel = async (order) => {
  try {
    // 使用 prompt 让用户输入取消原因
    const { value: cancelReason } = await ElMessageBox.prompt('请输入取消原因（选填）', '取消订单', {
      confirmButtonText: '确认取消',
      cancelButtonText: '暂不取消',
      inputPlaceholder: '请输入取消原因',
      inputType: 'textarea',
    })
    
    loading.value = true
    const res = await cancelOrder({
      orderId: order.id,
      cancelReason: cancelReason || '用户主动取消'
    })
    
    if (res.code === 20000) {
      ElMessage.success('订单已取消')
      loadOrders() // 刷新列表
    } else {
      ElMessage.error(res.message || '取消失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
      ElMessage.error('系统繁忙，请稍后再试')
    }
  } finally {
    loading.value = false
  }
}

const handleComment = (order) => {
  currentOrder.value = order
  commentForm.rating = 5
  commentForm.content = ''
  commentDialogVisible.value = true
}

const addQuickTag = (tag) => {
  if (commentForm.content) {
    commentForm.content += '，' + tag
  } else {
    commentForm.content = tag
  }
}

const submitComment = async () => {
  if (!commentForm.content.trim()) {
    ElMessage.warning('请填写评价内容')
    return
  }
  if (commentForm.rating < 1) {
    ElMessage.warning('请选择评分')
    return
  }
  
  submitting.value = true
  try {
    const data = {
      orderId: currentOrder.value.id,
      userId: userStore.userInfo?.id,
      rating: commentForm.rating,
      content: commentForm.content.trim()
    }
    
    const res = await submitCommentApi(data)
    if (res.code === 20000) {
      ElMessage.success('评价提交成功！')
      commentDialogVisible.value = false
      // 标记订单已评价（前端临时状态）
      const order = orders.value.find(o => o.id === currentOrder.value.id)
      if (order) {
        order.hasComment = true
      }
    } else {
      ElMessage.error(res.message || '评价提交失败')
    }
  } catch (error) {
    console.error(error)
    ElMessage.error('系统繁忙，请稍后再试')
  } finally {
    submitting.value = false
  }
}

const handleDelete = async (order) => {
  try {
    await ElMessageBox.confirm('确定要删除这个订单吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    ElMessage.info('删除订单功能开发中...')
  } catch {
    // 用户取消
  }
}

watch(activeStatus, () => {
  pagination.value.current = 1
  loadOrders()
})

onMounted(() => {
  loadOrders()
})
</script>

<style scoped>
.orders-container {
  min-height: 100vh;
  background-color: #f5f7fa;
  padding-bottom: 40px;
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif;
}

.container {
  max-width: 800px;
  margin: 0 auto;
  padding: 0 15px;
}

/* 顶部 Header */
.page-header {
  background: white;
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

.page-header h1 {
  font-size: 18px;
  font-weight: 600;
  margin: 0;
  color: #333;
}

.back-btn {
  font-size: 16px;
  color: #666;
}

.placeholder {
  width: 40px;
}

.main-content {
  padding-top: 20px;
}

/* 状态筛选 */
.status-tabs {
  background: white;
  border-radius: 12px;
  padding: 5px;
  display: flex;
  margin-bottom: 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.03);
}

.tab-item {
  flex: 1;
  text-align: center;
  padding: 12px 0;
  font-size: 14px;
  color: #666;
  cursor: pointer;
  border-radius: 8px;
  transition: all 0.3s;
}

.tab-item.active {
  color: #ff6b00;
  background: #fff5e6;
  font-weight: 600;
}

/* 订单卡片 */
.order-card {
  background: white;
  border-radius: 12px;
  margin-bottom: 15px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0,0,0,0.03);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  border-bottom: 1px solid #f5f5f5;
  background: #fafafa;
}

.order-no {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #666;
}

.order-no .el-icon {
  color: #999;
}

.order-status {
  font-size: 14px;
  font-weight: 600;
  padding: 4px 12px;
  border-radius: 12px;
}

.status-0 { color: #f44336; background: #ffebee; }
.status-1 { color: #ff9800; background: #fff3e0; }
.status-2 { color: #ff6b00; background: #fff5e6; }
.status-3 { color: #4caf50; background: #e8f5e9; }
.status-4 { color: #999; background: #f5f5f5; }
.status-5 { color: #f44336; background: #ffebee; }
.status-6 { color: #999; background: #f5f5f5; }

.card-body {
  display: flex;
  justify-content: space-between;
  padding: 20px;
}

.order-info {
  flex: 1;
}

.info-row {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
}

.info-row:last-child {
  margin-bottom: 0;
}

.info-row .label {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #999;
  font-size: 14px;
  width: 100px;
  flex-shrink: 0;
}

.info-row .label .el-icon {
  font-size: 16px;
}

.info-row .value {
  color: #333;
  font-size: 14px;
}

.info-row .value.remark {
  color: #666;
  font-style: italic;
}

.order-amount {
  text-align: right;
  padding-left: 20px;
  border-left: 1px solid #f5f5f5;
  min-width: 120px;
}

.amount-label {
  font-size: 12px;
  color: #999;
  margin-bottom: 5px;
}

.amount-value {
  font-size: 24px;
  color: #ff6b00;
  font-weight: bold;
  margin-bottom: 5px;
}

.paid-amount {
  font-size: 12px;
  color: #999;
}

.card-footer {
  padding: 12px 20px;
  border-top: 1px solid #f5f5f5;
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.btn-cancel {
  border-color: #ddd;
  color: #666;
}

.btn-pay {
  background: linear-gradient(135deg, #ff9a00 0%, #ff6b00 100%);
  border: none;
}

.btn-comment {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  border: none;
}

.btn-delete {
  border-color: #f44336;
  color: #f44336;
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 80px 20px;
  color: #999;
}

.empty-icon {
  font-size: 80px;
  color: #ddd;
  margin-bottom: 20px;
}

.empty-state p {
  font-size: 16px;
  margin-bottom: 20px;
}

/* 分页 */
.pagination-wrapper {
  margin-top: 30px;
  display: flex;
  justify-content: center;
}

/* 响应式 */
@media (max-width: 600px) {
  .card-body {
    flex-direction: column;
  }
  
  .order-amount {
    text-align: left;
    padding-left: 0;
    padding-top: 15px;
    border-left: none;
    border-top: 1px solid #f5f5f5;
    margin-top: 15px;
  }
}

/* 已评价按钮样式 */
.btn-commented {
  background: #f0f9f0;
  border-color: #4caf50;
  color: #4caf50;
}

/* 评价对话框样式 */
.comment-dialog :deep(.el-dialog__header) {
  border-bottom: 1px solid #f0f0f0;
  margin-right: 0;
  padding-bottom: 15px;
}

.comment-form {
  padding: 10px 0;
}

.form-item {
  margin-bottom: 20px;
}

.item-label {
  font-size: 14px;
  color: #333;
  font-weight: 500;
  margin-bottom: 10px;
}

.order-brief {
  background: #f9f9f9;
  padding: 12px 15px;
  border-radius: 8px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.order-no-text {
  color: #666;
  font-size: 13px;
}

.order-date {
  color: #ff6b00;
  font-weight: 500;
}

.comment-form :deep(.el-rate) {
  height: 36px;
}

.comment-form :deep(.el-rate__icon) {
  font-size: 28px;
}

.comment-form :deep(.el-textarea__inner) {
  border-radius: 8px;
  resize: none;
}

.quick-tags {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
  margin-top: 15px;
}

.tag-title {
  font-size: 13px;
  color: #999;
}

.quick-tag {
  cursor: pointer;
  border-radius: 12px;
  transition: all 0.3s;
}

.quick-tag:hover {
  background: #ff6b00;
  border-color: #ff6b00;
  color: white;
}

.comment-dialog :deep(.el-dialog__footer) {
  border-top: 1px solid #f0f0f0;
  padding-top: 15px;
}

.comment-dialog :deep(.el-button--primary) {
  background: linear-gradient(135deg, #ff9a00 0%, #ff6b00 100%);
  border: none;
}
</style>
