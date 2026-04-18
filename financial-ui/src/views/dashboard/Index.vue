<template>
  <div class="app-container">
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-row">
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-item">
            <div class="stat-icon" style="background: #409eff;">
              <el-icon size="32"><Document /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.todayOrders }}</div>
              <div class="stat-label">今日订单</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-item">
            <div class="stat-icon" style="background: #67c23a;">
              <el-icon size="32"><Money /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">¥{{ stats.todayIncome }}</div>
              <div class="stat-label">今日收入</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-item">
            <div class="stat-icon" style="background: #e6a23c;">
              <el-icon size="32"><User /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.todayVisitors }}</div>
              <div class="stat-label">今日访客</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-item">
            <div class="stat-icon" style="background: #f56c6c;">
              <el-icon size="32"><Calendar /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.pendingOrders }}</div>
              <div class="stat-label">待处理预约</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20" style="margin-top: 20px;">
      <!-- 本周订单趋势 -->
      <el-col :span="24">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>本周订单趋势</span>
            </div>
          </template>
          <div ref="weeklyTrendChart" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <!-- 最新订单 -->
      <el-col :span="24">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>最新订单</span>
              <el-button type="text" @click="goToOrders">查看全部</el-button>
            </div>
          </template>
          <el-table :data="recentOrders" style="width: 100%">
            <el-table-column prop="orderNo" label="订单号" width="160"></el-table-column>
            <el-table-column prop="customerName" label="客户"></el-table-column>
            <el-table-column prop="totalAmount" label="金额">
              <template #default="scope">
                ¥{{ scope.row.totalAmount }}
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态">
              <template #default="scope">
                <el-tag :type="getStatusType(scope.row.status)">{{ getStatusText(scope.row.status) }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
    
    <el-row :gutter="20" style="margin-top: 20px;">
      <!-- 最新评论 -->
      <el-col :span="24">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>最新评论</span>
              <el-button type="text" @click="goToComments">查看全部</el-button>
            </div>
          </template>
          <el-table :data="recentComments" style="width: 100%">
            <el-table-column prop="userName" label="用户"></el-table-column>
            <el-table-column prop="content" label="评论内容" show-overflow-tooltip></el-table-column>
            <el-table-column prop="rating" label="评分">
              <template #default="scope">
                <el-rate v-model="scope.row.rating" disabled></el-rate>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { Document, Money, User, Calendar } from '@element-plus/icons-vue'
import { getDashboardStats, getRecentOrders, getRecentComments, getWeeklyTrend } from '../../api/dashboard'
import * as echarts from 'echarts'

const router = useRouter()

const stats = reactive({
  todayOrders: 0,
  todayIncome: 0,
  todayVisitors: 0,
  pendingOrders: 0
})

const recentOrders = ref([])
const recentComments = ref([])
const weeklyTrendChart = ref(null)
let weeklyChartInstance = null

const getStatusType = (status) => {
  const typeMap = {
    0: 'info',
    1: 'warning',
    2: 'success',
    3: 'danger',
    4: ''
  }
  return typeMap[status] || 'info'
}

const getStatusText = (status) => {
  const textMap = {
    0: '待确认',
    1: '已确认',
    2: '已完成',
    3: '已取消',
    4: '已退款'
  }
  return textMap[status] || '未知'
}

const goToOrders = () => {
  router.push('/order')
}

const goToComments = () => {
  router.push('/comment')
}

// 初始化订单状态分布饼图
const initWeeklyTrendChart = (data) => {
  if (!weeklyTrendChart.value) return
  
  if (weeklyChartInstance) {
    weeklyChartInstance.dispose()
  }
  
  weeklyChartInstance = echarts.init(weeklyTrendChart.value)
  
  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{a} <br/>{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      left: 'left',
      top: 'center'
    },
    series: [
      {
        name: '订单状态分布',
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: true,
          formatter: '{b}: {c} ({d}%)'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: '16',
            fontWeight: 'bold'
          },
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        },
        data: data
      }
    ],
    color: ['#409eff', '#67c23a', '#e6a23c', '#f56c6c', '#909399']
  }
  
  weeklyChartInstance.setOption(option)
}

// 窗口大小变化时重新渲染图表
const handleResize = () => {
  weeklyChartInstance?.resize()
}

const loadDashboardData = async () => {
  try {
    // 加载统计数据
    const statsRes = await getDashboardStats()
    if (statsRes.code === 20000) {
      Object.assign(stats, statsRes.data)
    }

    // 加载最新订单
    const ordersRes = await getRecentOrders()
    if (ordersRes.code === 20000) {
      recentOrders.value = ordersRes.data || []
    }

    // 加载最新评论
    const commentsRes = await getRecentComments()
    if (commentsRes.code === 20000) {
      recentComments.value = commentsRes.data || []
    }

    // 加载本周订单趋势
    const trendRes = await getWeeklyTrend()
    if (trendRes.code === 20000 && trendRes.data) {
      await nextTick()
      initWeeklyTrendChart(trendRes.data)
    }
  } catch (error) {
    console.error('加载仪表盘数据失败:', error)
  }
}

onMounted(() => {
  loadDashboardData()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  weeklyChartInstance?.dispose()
})
</script>

<style scoped>
.stat-row {
  margin-bottom: 20px;
}

.stat-card {
  cursor: pointer;
}

.stat-item {
  display: flex;
  align-items: center;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  margin-right: 16px;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chart-container {
  width: 100%;
  height: 300px;
}
</style>
