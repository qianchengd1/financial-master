<template>
  <div class="app-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>订单管理</span>
        </div>
      </template>
      
      <!-- 搜索表单 -->
      <el-form :model="searchForm" label-width="80px" inline>
        <el-form-item label="订单号">
          <el-input v-model="searchForm.orderNo" placeholder="请输入订单号"></el-input>
        </el-form-item>
        <el-form-item label="联系人">
          <el-input v-model="searchForm.contactName" placeholder="请输入联系人"></el-input>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="待支付" :value="0"></el-option>
            <el-option label="已支付待确认" :value="1"></el-option>
            <el-option label="已确认" :value="2"></el-option>
            <el-option label="服务完成" :value="3"></el-option>
            <el-option label="已取消" :value="4"></el-option>
            <el-option label="退款中" :value="5"></el-option>
            <el-option label="已退款" :value="6"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="采摘日期">
          <el-date-picker
            v-model="searchForm.pickingDate"
            type="date"
            placeholder="选择日期"
            value-format="YYYY-MM-DD"
          ></el-date-picker>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      
      <!-- 订单列表 -->
      <el-table :data="orderList" border style="width: 100%" v-loading="loading">
        <el-table-column prop="orderNo" label="订单号" width="180"></el-table-column>
        <el-table-column prop="contactName" label="联系人" width="100"></el-table-column>
        <el-table-column prop="contactPhone" label="联系电话" width="120"></el-table-column>
        <el-table-column prop="pickingDate" label="采摘日期" width="120"></el-table-column>
        <el-table-column prop="persons" label="人数" width="60"></el-table-column>
        <el-table-column prop="totalAmount" label="订单金额" width="100">
          <template #default="scope">
            ¥{{ scope.row.totalAmount }}
          </template>
        </el-table-column>
        <el-table-column prop="paidAmount" label="实付金额" width="100">
          <template #default="scope">
            ¥{{ scope.row.paidAmount }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="110">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">{{ getStatusText(scope.row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160"></el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button size="small" @click="handleDetail(scope.row)">详情</el-button>
            <el-button 
              v-if="scope.row.status === 1" 
              size="small" 
              type="success" 
              @click="handleConfirm(scope.row)"
            >确认</el-button>
            <el-button 
              v-if="scope.row.status === 2" 
              size="small" 
              type="primary" 
              @click="handleComplete(scope.row)"
            >完成</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <el-pagination
        v-model:current-page="pagination.pageNo"
        v-model:page-size="pagination.pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        style="margin-top: 20px; text-align: right;"
      />
    </el-card>
    
    <!-- 订单详情弹窗 -->
    <el-dialog title="订单详情" v-model="detailDialogVisible" width="800px">
      <el-descriptions :column="2" border v-if="currentOrder">
        <el-descriptions-item label="订单号">{{ currentOrder.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentOrder.status)">{{ getStatusText(currentOrder.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="联系人">{{ currentOrder.contactName }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ currentOrder.contactPhone }}</el-descriptions-item>
        <el-descriptions-item label="采摘日期">{{ currentOrder.pickingDate }}</el-descriptions-item>
        <el-descriptions-item label="采摘人数">{{ currentOrder.persons }}人</el-descriptions-item>
        <el-descriptions-item label="订单金额">¥{{ currentOrder.totalAmount }}</el-descriptions-item>
        <el-descriptions-item label="实付金额">¥{{ currentOrder.paidAmount }}</el-descriptions-item>
        <el-descriptions-item label="优惠金额">¥{{ currentOrder.discountAmount || 0 }}</el-descriptions-item>
        <el-descriptions-item label="支付方式">{{ currentOrder.payMethod || '-' }}</el-descriptions-item>
        <el-descriptions-item label="支付时间">{{ currentOrder.payTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="确认时间">{{ currentOrder.confirmTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间" :span="2">{{ currentOrder.createTime }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ currentOrder.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
      
      <el-divider>订单明细</el-divider>
      
      <el-table :data="orderItems" border style="width: 100%">
        <el-table-column prop="fruitName" label="水果名称"></el-table-column>
        <el-table-column prop="unitPrice" label="单价（元/斤）">
          <template #default="scope">
            ¥{{ scope.row.unitPrice }}
          </template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量（斤）"></el-table-column>
        <el-table-column prop="amount" label="小计">
          <template #default="scope">
            ¥{{ scope.row.amount }}
          </template>
        </el-table-column>
      </el-table>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="detailDialogVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getOrderList, getOrderDetail, confirmOrder, completeOrder } from '../../api/order'

const loading = ref(false)
const detailDialogVisible = ref(false)
const currentOrder = ref(null)
const orderItems = ref([])

// 搜索表单
const searchForm = reactive({
  orderNo: '',
  contactName: '',
  status: null,
  pickingDate: ''
})

// 分页
const pagination = reactive({
  pageNo: 1,
  pageSize: 10,
  total: 0
})

// 订单列表
const orderList = ref([])

const getStatusType = (status) => {
  const typeMap = {
    0: 'info',
    1: 'warning',
    2: 'primary',
    3: 'success',
    4: 'info',
    5: 'warning',
    6: 'danger'
  }
  return typeMap[status] || 'info'
}

const getStatusText = (status) => {
  const textMap = {
    0: '待支付',
    1: '已支付待确认',
    2: '已确认',
    3: '服务完成',
    4: '已取消',
    5: '退款中',
    6: '已退款'
  }
  return textMap[status] || '未知'
}

const loadOrderList = async () => {
  loading.value = true
  try {
    const params = {
      pageNo: pagination.pageNo,
      pageSize: pagination.pageSize,
      orderNo: searchForm.orderNo || undefined,
      contactName: searchForm.contactName || undefined,
      status: searchForm.status,
      pickingDate: searchForm.pickingDate || undefined
    }
    const res = await getOrderList(params)
    if (res.code === 20000) {
      orderList.value = res.data.records || []
      pagination.total = res.data.total || 0
    }
  } catch (error) {
    console.error('加载订单列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.pageNo = 1
  loadOrderList()
}

const handleReset = () => {
  searchForm.orderNo = ''
  searchForm.contactName = ''
  searchForm.status = null
  searchForm.pickingDate = ''
  handleSearch()
}

const handleSizeChange = (size) => {
  pagination.pageSize = size
  loadOrderList()
}

const handleCurrentChange = (page) => {
  pagination.pageNo = page
  loadOrderList()
}

const handleDetail = async (row) => {
  try {
    const res = await getOrderDetail(row.id)
    if (res.code === 20000) {
      currentOrder.value = res.data.order
      orderItems.value = res.data.items || []
      detailDialogVisible.value = true
    }
  } catch (error) {
    ElMessage.error('加载订单详情失败')
  }
}

const handleConfirm = (row) => {
  ElMessageBox.confirm('确认该订单？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await confirmOrder(row.id)
      if (res.code === 20000) {
        ElMessage.success('确认成功')
        loadOrderList()
      } else {
        ElMessage.error(res.message || '确认失败')
      }
    } catch (error) {
      ElMessage.error('确认失败')
    }
  }).catch(() => {})
}

const handleComplete = (row) => {
  ElMessageBox.confirm('确认该订单已完成服务？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await completeOrder(row.id)
      if (res.code === 20000) {
        ElMessage.success('订单已完成')
        loadOrderList()
      } else {
        ElMessage.error(res.message || '操作失败')
      }
    } catch (error) {
      ElMessage.error('操作失败')
    }
  }).catch(() => {})
}

onMounted(() => {
  loadOrderList()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
