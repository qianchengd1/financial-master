<template>
  <div class="booking-container">
    <!-- 顶部导航 -->
    <div class="page-header">
      <div class="header-content container">
        <el-button link class="back-btn" @click="$router.go(-1)">
           <el-icon><ArrowLeft /></el-icon> 返回
        </el-button>
        <h1>预约采摘</h1>
        <div class="placeholder"></div>
      </div>
    </div>

    <div class="main-content container">
      <!-- 预约表单卡片 -->
      <div class="booking-card">
        <div class="card-header">
           <el-icon class="title-icon"><Calendar /></el-icon>
           <h2>填写预约信息</h2>
        </div>
        
        <el-form 
          :model="form" 
          :rules="rules" 
          ref="formRef" 
          label-position="top"
          class="booking-form"
        >
          <div class="form-row">
            <el-form-item label="采摘日期" prop="pickingDate" class="form-item-half">
              <el-date-picker
                v-model="form.pickingDate"
                type="date"
                placeholder="选择日期"
                :disabled-date="disabledDate"
                style="width: 100%"
                format="YYYY-MM-DD"
                value-format="YYYY-MM-DD"
              />
            </el-form-item>

            <el-form-item label="入园人数" prop="persons" class="form-item-half">
              <el-input-number
                v-model="form.persons"
                :min="1"
                :max="maxPersons"
                style="width: 100%"
                :disabled="!selectedSchedule"
              />
            </el-form-item>
          </div>

          <div class="form-row">
             <el-form-item label="联系人姓名" prop="contactName" class="form-item-half">
              <el-input v-model="form.contactName" placeholder="请输入姓名" prefix-icon="User" />
            </el-form-item>
  
            <el-form-item label="联系电话" prop="contactPhone" class="form-item-half">
              <el-input v-model="form.contactPhone" placeholder="请输入手机号" prefix-icon="Phone" />
            </el-form-item>
          </div>

          <el-form-item label="备注说明" prop="remark">
            <el-input 
              v-model="form.remark" 
              type="textarea" 
              :rows="3"
              placeholder="如有特殊需求请在此备注（选填）" 
            />
          </el-form-item>
        </el-form>
      </div>

      <!-- 优惠券选择卡片 -->
      <div class="coupon-card">
        <div class="card-header">
           <el-icon class="title-icon"><Ticket /></el-icon>
           <h2>优惠券</h2>
        </div>
        
        <div class="coupon-selector" @click="showCouponDialog">
          <div class="coupon-info" v-if="selectedCoupon">
            <span class="coupon-name">{{ selectedCoupon.name }}</span>
            <span class="coupon-discount">-¥{{ discountAmount }}</span>
          </div>
          <div class="coupon-placeholder" v-else>
            <span>{{ availableCoupons && availableCoupons.length > 0 ? `${availableCoupons.length}张可用` : '暂无可用优惠券' }}</span>
          </div>
          <el-icon><ArrowRight /></el-icon>
        </div>
      </div>

      <!-- 费用明细卡片 -->
      <div class="price-card">
        <div class="card-header">
           <el-icon class="title-icon"><Wallet /></el-icon>
           <h2>费用明细</h2>
        </div>
        
        <div class="price-list">
          <div class="price-item">
            <span class="label">入园门票</span>
            <span class="value">¥{{ entranceFee }}/人</span>
          </div>
          <div class="price-item">
            <span class="label">预约人数</span>
            <span class="value">x {{ form.persons }}</span>
          </div>
          <div class="price-item discount" v-if="selectedCoupon">
            <span class="label">优惠券抵扣</span>
            <span class="value">-¥{{ discountAmount }}</span>
          </div>
          <div class="divider"></div>
          <div class="price-total">
            <span class="label">预计支付</span>
            <span class="value total-price">¥{{ finalAmount }}</span>
          </div>
        </div>
      </div>
      
      <!-- 预约须知 -->
      <div class="notice-card">
         <h3><el-icon><Warning /></el-icon> 预约须知</h3>
         <ul>
           <li>请提前至少1天进行预约，以便我们做好接待准备。</li>
           <li>入园费用仅包含入园资格及免费品尝，带走水果需按斤称重付费。</li>
           <li>如需取消或变更预约，请提前联系客服或在我的订单中操作。</li>
           <li>建议穿着舒适的运动鞋和长袖衣裤，防止蚊虫叮咬。</li>
         </ul>
      </div>

      <!-- 底部提交栏 -->
      <div class="bottom-action-bar">
        <div class="price-summary">
          <span>合计:</span>
          <span class="amount">¥{{ finalAmount }}</span>
          <span class="discount-tag" v-if="selectedCoupon">已优惠¥{{ discountAmount }}</span>
        </div>
        <el-button
          type="primary"
          size="large"
          class="submit-btn"
          @click="handleSubmit"
          :loading="submitting"
        >
          立即提交预约
        </el-button>
      </div>
    </div>

    <!-- 优惠券选择对话框 -->
    <el-dialog
      v-model="couponDialogVisible"
      title="选择优惠券"
      width="400px"
      class="coupon-dialog"
    >
      <div class="coupon-list" v-if="availableCoupons.length > 0">
        <div
          class="coupon-item"
          v-for="coupon in availableCoupons"
          :key="coupon.id"
          :class="{ selected: selectedCoupon?.id === coupon.id }"
          @click="selectCoupon(coupon)"
        >
          <div class="coupon-left">
            <div class="coupon-amount">
              <span class="symbol" v-if="coupon.type === 1">¥</span>
              <span class="number">{{ coupon.type === 1 ? coupon.amount : (coupon.discount ? (coupon.discount * 10).toFixed(1) + '折' : '-') }}</span>
            </div>
            <div class="coupon-condition">满{{ coupon.minOrderAmount }}可用</div>
          </div>
          <div class="coupon-right">
            <div class="coupon-title">{{ coupon.name }}</div>
            <div class="coupon-time">有效期至 {{ formatDate(coupon.endTime) }}</div>
          </div>
          <div class="coupon-check" v-if="selectedCoupon?.id === coupon.id">
            <el-icon><CircleCheck /></el-icon>
          </div>
        </div>
      </div>
      <div class="no-coupon" v-else>
        <el-empty description="暂无可用优惠券" />
      </div>
      <div class="coupon-actions">
        <el-button @click="clearCoupon">不使用优惠券</el-button>
        <el-button type="primary" @click="couponDialogVisible = false">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { useUserStore } from '../../store/user'
import { ArrowLeft, User, Phone, Warning, ArrowRight, CircleCheck, Calendar, Ticket, Wallet } from '@element-plus/icons-vue'
import { submitOrder, getAvailableCoupons, getAvailableSchedule, getMyCoupons } from '../../api/client'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref(null)
const submitting = ref(false)
const entranceFee = ref(50) // 入园费单价

// 优惠券相关
const couponDialogVisible = ref(false)
const availableCoupons = ref([])
const selectedCoupon = ref(null)
const userCoupons = ref([])

const form = ref({
  pickingDate: '',
  persons: 1,
  contactName: '',
  contactPhone: '',
  remark: ''
})

// 初始化用户信息
if (userStore.userInfo) {
  form.value.contactName = userStore.userInfo.name || ''
  form.value.contactPhone = userStore.userInfo.phone || ''
}

// 可预约的最大人数
const maxPersons = ref(20)
const selectedSchedule = ref(null)

const rules = {
  pickingDate: [{ required: true, message: '请选择采摘日期', trigger: 'change' }],
  persons: [{ required: true, message: '请输入采摘人数', trigger: 'blur' }],
  contactName: [{ required: true, message: '请输入联系人姓名', trigger: 'blur' }],
  contactPhone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

const totalAmount = computed(() => {
  return (entranceFee.value * form.value.persons).toFixed(2)
})

// 优惠金额
const discountAmount = computed(() => {
  if (!selectedCoupon.value) return '0.00'
  const coupon = selectedCoupon.value
  if (coupon.type === 1) {
    // 满减券
    return coupon.amount.toFixed(2)
  } else if (coupon.type === 2) {
    // 折扣券
    const discount = parseFloat(totalAmount.value) * (1 - coupon.discount)
    return discount.toFixed(2)
  }
  return '0.00'
})

// 最终支付金额
const finalAmount = computed(() => {
  const total = parseFloat(totalAmount.value)
  const discount = parseFloat(discountAmount.value)
  return Math.max(0, total - discount).toFixed(2)
})

const disabledDate = (date) => {
  return date.getTime() < Date.now() - 86400000
}

// 加载可预约日期
const loadAvailableSchedule = async () => {
  if (!form.value.pickingDate) return
  
  try {
    const res = await getAvailableSchedule()
    if (res.code === 20000) {
      const schedule = res.data.find(s => s.date === form.value.pickingDate)
      if (schedule) {
        selectedSchedule.value = schedule
        maxPersons.value = schedule.maxCapacity - schedule.bookedCount
        
        // 如果当前人数超过可用名额，自动调整
        if (form.value.persons > maxPersons.value) {
          form.value.persons = maxPersons.value
        }
      } else {
        selectedSchedule.value = null
        maxPersons.value = 0
        form.value.persons = 1
      }
    }
  } catch (error) {
    console.error('加载可预约日期失败', error)
    selectedSchedule.value = null
    maxPersons.value = 0
    form.value.persons = 1
  }
}

// 加载可用优惠券
const loadCoupons = async () => {
  try {
    // 先加载用户拥有的优惠券
    const userCouponsRes = await getMyCoupons(userStore.userInfo?.id)
    if (userCouponsRes.code === 20000) {
      userCoupons.value = userCouponsRes.data || []
    }
    
    // 再加载满足条件的可用优惠券
    const res = await getAvailableCoupons(parseFloat(totalAmount.value))
    if (res.code === 20000) {
      // 过滤出用户实际拥有的优惠券
      const userCouponIds = userCoupons.value.map(uc => uc.couponId)
      availableCoupons.value = (res.data || []).filter(coupon =>
        userCouponIds.includes(coupon.id)
      )
      
      // 检查已选优惠券是否仍然可用
      if (selectedCoupon.value) {
        const stillAvailable = availableCoupons.value.find(c => c.id === selectedCoupon.value.id)
        if (!stillAvailable) {
          selectedCoupon.value = null
        }
      }
    }
  } catch (error) {
    console.error('加载优惠券失败', error)
  }
}

// 显示优惠券对话框
const showCouponDialog = () => {
  loadCoupons()
  couponDialogVisible.value = true
}

// 选择优惠券
const selectCoupon = (coupon) => {
  selectedCoupon.value = coupon
}

// 清除优惠券
const clearCoupon = () => {
  selectedCoupon.value = null
  couponDialogVisible.value = false
}

// 格式化日期
const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}

// 监听人数变化，重新加载优惠券
watch(() => form.value.persons, () => {
  if (selectedCoupon.value) {
    // 检查优惠券最低消费是否满足
    if (parseFloat(totalAmount.value) < selectedCoupon.value.minOrderAmount) {
      selectedCoupon.value = null
      ElMessage.warning('订单金额变化，已取消优惠券')
    }
  }
})

// 监听日期变化，更新最大可预约人数
watch(() => form.value.pickingDate, () => {
  loadAvailableSchedule()
})

onMounted(() => {
  loadCoupons()
})

// 在提交订单前再次验证优惠券有效性
const validateCouponBeforeSubmit = () => {
  if (!selectedCoupon.value) return true
  
  // 检查用户是否还拥有该优惠券
  const userHasCoupon = userCoupons.value.some(uc => uc.couponId === selectedCoupon.value.id)
  if (!userHasCoupon) {
    selectedCoupon.value = null
    ElMessage.warning('优惠券已失效，请重新选择')
    return false
  }
  
  // 检查订单金额是否满足优惠券最低消费要求
  if (parseFloat(totalAmount.value) < selectedCoupon.value.minOrderAmount) {
    selectedCoupon.value = null
    ElMessage.warning('订单金额不满足优惠券使用条件，已取消优惠券')
    return false
  }
  
  return true
}

const handleSubmit = async () => {
  if (!userStore.userInfo || !userStore.userInfo.id) {
    ElMessage.warning('请先登录')
    router.push('/user-login')
    return
  }

  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      // 验证优惠券有效性
      if (!validateCouponBeforeSubmit()) {
        return
      }
      
      submitting.value = true
      try {
        // 构造提交数据
        const submitData = {
          ...form.value,
          totalAmount: parseFloat(totalAmount.value),
          userId: userStore.userInfo.id,
          couponId: selectedCoupon.value?.id || null,
          discountAmount: parseFloat(discountAmount.value),
          paidAmount: parseFloat(finalAmount.value)
        }
        
        // 调用 API
        const res = await submitOrder(submitData)
        
        if (res.code === 20000) {
          ElMessage.success('预约提交成功！')
          router.push('/my-orders')
        } else {
          ElMessage.error(res.message || '预约失败，请重试')
        }
      } catch (error) {
        console.error(error)
        ElMessage.error('系统繁忙，请稍后再试')
      } finally {
        submitting.value = false
      }
    }
  })
}
</script>

<style scoped>
.booking-container {
  min-height: 100vh;
  background-color: #f5f7fa;
  padding-bottom: 80px;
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

/* 卡片通用样式 */
.booking-card, .price-card, .notice-card {
  background: white;
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.03);
}

.card-header {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
  border-bottom: 1px solid #f0f0f0;
  padding-bottom: 15px;
}

.card-header h2 {
  font-size: 18px;
  margin: 0;
  color: #333;
}

.title-icon {
  font-size: 24px;
  margin-right: 10px;
}

/* 表单样式 */
.form-row {
  display: flex;
  gap: 20px;
}

.form-item-half {
  flex: 1;
}

/* 价格明细 */
.price-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.price-item {
  display: flex;
  justify-content: space-between;
  color: #666;
  font-size: 15px;
}

.divider {
  height: 1px;
  background: #eee;
  margin: 5px 0;
}

.price-total {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: bold;
}

.total-price {
  color: #ff6b00;
  font-size: 24px;
}

/* 须知 */
.notice-card h3 {
  font-size: 16px;
  color: #333;
  margin: 0 0 15px;
  display: flex;
  align-items: center;
  gap: 5px;
}

.notice-card h3 .el-icon {
  color: #e6a23c;
}

.notice-card ul {
  margin: 0;
  padding-left: 20px;
  color: #666;
  font-size: 14px;
  line-height: 1.6;
}

.notice-card li {
  margin-bottom: 8px;
}

/* 底部操作栏 */
.bottom-action-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: white;
  padding: 10px 20px;
  box-shadow: 0 -2px 10px rgba(0,0,0,0.05);
  display: flex;
  justify-content: space-between;
  align-items: center;
  z-index: 99;
}

.price-summary {
  display: flex;
  align-items: baseline;
  gap: 10px;
  font-size: 16px;
  color: #333;
}

.price-summary .amount {
  color: #ff6b00;
  font-size: 24px;
  font-weight: bold;
}

.submit-btn {
  background: linear-gradient(135deg, #ff9a00 0%, #ff6b00 100%);
  border: none;
  border-radius: 24px;
  padding: 0 40px;
  font-size: 16px;
  height: 48px;
}

.submit-btn:hover {
  background: linear-gradient(135deg, #ffaa00 0%, #ff7b00 100%);
  opacity: 0.9;
}

/* 优惠券卡片 */
.coupon-card {
  background: white;
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.03);
}

.coupon-selector {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px;
  background: #f9f9f9;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.coupon-selector:hover {
  background: #f0f0f0;
}

.coupon-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.coupon-name {
  font-size: 16px;
  color: #333;
}

.coupon-discount {
  font-size: 16px;
  color: #ff6b00;
  font-weight: bold;
}

.coupon-placeholder {
  font-size: 16px;
  color: #999;
}

/* 优惠券对话框 */
.coupon-list {
  max-height: 400px;
  overflow-y: auto;
}

.coupon-item {
  display: flex;
  align-items: center;
  padding: 15px;
  margin-bottom: 15px;
  background: linear-gradient(90deg, #fff9f0 0%, #ffffff 100%);
  border: 1px dashed #ffd7a0;
  border-radius: 8px;
  cursor: pointer;
  position: relative;
  transition: all 0.3s;
}

.coupon-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(255, 107, 0, 0.15);
}

.coupon-item.selected {
  border: 1px solid #ff6b00;
  background: linear-gradient(90deg, #fff0e6 0%, #ffffff 100%);
}

.coupon-left {
  text-align: center;
  padding-right: 15px;
  border-right: 1px dashed #ffd7a0;
  margin-right: 15px;
}

.coupon-amount {
  display: flex;
  align-items: baseline;
  margin-bottom: 5px;
}

.coupon-amount .symbol {
  font-size: 14px;
  color: #ff6b00;
  font-weight: bold;
}

.coupon-amount .number {
  font-size: 24px;
  color: #ff6b00;
  font-weight: bold;
}

.coupon-condition {
  font-size: 12px;
  color: #999;
}

.coupon-right {
  flex: 1;
}

.coupon-title {
  font-size: 16px;
  color: #333;
  margin-bottom: 5px;
  font-weight: 500;
}

.coupon-time {
  font-size: 12px;
  color: #999;
}

.coupon-check {
  position: absolute;
  top: -8px;
  right: -8px;
  background: #ff6b00;
  border-radius: 50%;
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
}

.no-coupon {
  text-align: center;
  padding: 30px 0;
}

.coupon-actions {
  display: flex;
  justify-content: space-between;
  margin-top: 20px;
}

.discount-tag {
  background: #fff9f0;
  color: #ff6b00;
  padding: 2px 8px;
  border-radius: 12px;
  font-size: 12px;
}

/* 响应式 */
@media (max-width: 600px) {
  .form-row {
    flex-direction: column;
    gap: 0;
  }
  
  .bottom-action-bar {
    padding: 10px 15px;
  }
  
  .coupon-item {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .coupon-left {
    border-right: none;
    border-bottom: 1px dashed #ffd7a0;
    padding-right: 0;
    padding-bottom: 10px;
    margin-right: 0;
    margin-bottom: 10px;
  }
}
</style>
