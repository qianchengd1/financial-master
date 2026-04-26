<template>
  <div class="app-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>优惠券管理</span>
          <el-button type="primary" @click="handleAdd">新增优惠券</el-button>
        </div>
      </template>
      
      <!-- 搜索表单 -->
      <el-form :model="searchForm" label-width="80px" inline>
        <el-form-item label="券名称">
          <el-input v-model="searchForm.name" placeholder="请输入优惠券名称"></el-input>
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="searchForm.type" placeholder="请选择类型" clearable>
            <el-option label="满减券" :value="1"></el-option>
            <el-option label="折扣券" :value="2"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="未开始" :value="0"></el-option>
            <el-option label="进行中" :value="1"></el-option>
            <el-option label="已结束" :value="2"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      
      <!-- 优惠券列表 -->
      <el-table :data="couponList" border style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column prop="name" label="券名称" width="150"></el-table-column>
        <el-table-column prop="type" label="类型" width="100">
          <template #default="scope">
            <el-tag v-if="scope.row.type === 1">满减券</el-tag>
            <el-tag v-else type="success">折扣券</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="优惠内容" width="150">
          <template #default="scope">
            <span v-if="scope.row.type === 1">满{{ scope.row.minOrderAmount }}减{{ scope.row.amount }}元</span>
            <span v-else>{{ (scope.row.discount * 10).toFixed(1) }}折</span>
          </template>
        </el-table-column>
        <el-table-column prop="totalCount" label="总数量" width="80"></el-table-column>
        <el-table-column prop="usedCount" label="已使用" width="80"></el-table-column>
        <el-table-column prop="receivedCount" label="已领取" width="80"></el-table-column>
        <el-table-column label="有效期" width="200">
          <template #default="scope">
            {{ scope.row.startTime }} ~ {{ scope.row.endTime }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag v-if="scope.row.status === 0" type="info">未开始</el-tag>
            <el-tag v-else-if="scope.row.status === 1" type="success">进行中</el-tag>
            <el-tag v-else type="warning">已结束</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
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
    
    <!-- 优惠券表单弹窗 -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="600px">
      <el-form :model="couponForm" :rules="rules" ref="couponFormRef" label-width="100px">
        <el-form-item label="券名称" prop="name">
          <el-input v-model="couponForm.name" placeholder="请输入优惠券名称"></el-input>
        </el-form-item>
        <el-form-item label="券类型" prop="type">
          <el-radio-group v-model="couponForm.type">
            <el-radio :label="1">满减券</el-radio>
            <el-radio :label="2">折扣券</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="最低消费" prop="minOrderAmount">
            <el-input-number v-model="couponForm.minOrderAmount" :min="0" :precision="2" style="width: 100%;"></el-input-number>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item :label="couponForm.type === 1 ? '减免金额' : '折扣比例'" :prop="couponForm.type === 1 ? 'amount' : 'discount'">
            <el-input-number
              v-model="couponAmount"
              :min="0"
              :max="couponForm.type === 2 ? 1 : 9999"
              :precision="couponForm.type === 1 ? 2 : 2"
              :step="couponForm.type === 2 ? 0.1 : 1"
              style="width: 100%;"
            ></el-input-number>
            <span v-if="couponForm.type === 2" style="margin-left: 8px; color: #909399;">（输入0.1-1.0，如0.7表示7折）</span>
          </el-form-item>
        </el-col>
      </el-row>
        <el-form-item label="发放数量" prop="totalCount">
          <el-input-number v-model="couponForm.totalCount" :min="1" style="width: 100%;"></el-input-number>
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="开始时间" prop="startTime">
              <el-date-picker
                v-model="couponForm.startTime"
                type="datetime"
                placeholder="选择开始时间"
                style="width: 100%;"
              ></el-date-picker>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结束时间" prop="endTime">
              <el-date-picker
                v-model="couponForm.endTime"
                type="datetime"
                placeholder="选择结束时间"
                style="width: 100%;"
              ></el-date-picker>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="使用说明" prop="description">
          <el-input v-model="couponForm.description" type="textarea" :rows="3" placeholder="请输入使用说明"></el-input>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="couponForm.status" placeholder="请选择状态">
            <el-option label="未开始" :value="0"></el-option>
            <el-option label="进行中" :value="1"></el-option>
            <el-option label="已结束" :value="2"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCouponList, addCoupon, updateCoupon, deleteCoupon } from '../../api/coupon'

const loading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const couponFormRef = ref(null)

// 搜索表单
const searchForm = reactive({
  name: '',
  type: null,
  status: null
})

// 分页
const pagination = reactive({
  pageNo: 1,
  pageSize: 10,
  total: 0
})

// 优惠券列表
const couponList = ref([])

// 优惠券表单
const couponForm = reactive({
  id: null,
  name: '',
  type: 1,
  minOrderAmount: 0,
  amount: 0,
  discount: 0,
  totalCount: 100,
  startTime: '',
  endTime: '',
  description: '',
  status: 0
})

const rules = {
  name: [
    { required: true, message: '请输入优惠券名称', trigger: 'blur' }
  ],
  type: [
    { required: true, message: '请选择券类型', trigger: 'change' }
  ],
  amount: [
    { required: true, message: '请输入减免金额', trigger: 'blur' }
  ],
  discount: [
    { required: true, message: '请输入折扣比例', trigger: 'blur' }
  ],
  totalCount: [
    { required: true, message: '请输入发放数量', trigger: 'blur' }
  ],
  startTime: [
    { required: true, message: '请选择开始时间', trigger: 'change' }
  ],
  endTime: [
    { required: true, message: '请选择结束时间', trigger: 'change' }
  ]
}

// 计算属性：根据类型动态绑定金额字段
const couponAmount = computed({
  get() {
    return couponForm.type === 1 ? couponForm.amount : couponForm.discount
  },
  set(value) {
    if (couponForm.type === 1) {
      couponForm.amount = value
    } else {
      couponForm.discount = value
    }
  }
})

// 监听类型变化，重置另一个字段
watch(() => couponForm.type, (newType) => {
  if (newType === 1) {
    couponForm.discount = 0
  } else {
    couponForm.amount = 0
  }
})

const loadCouponList = async () => {
  loading.value = true
  try {
    const params = {
      pageNo: pagination.pageNo,
      pageSize: pagination.pageSize,
      name: searchForm.name || undefined,
      type: searchForm.type,
      status: searchForm.status
    }
    const res = await getCouponList(params)
    if (res.code === 20000) {
      couponList.value = res.data.records || []
      pagination.total = res.data.total || 0
    }
  } catch (error) {
    console.error('加载优惠券列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.pageNo = 1
  loadCouponList()
}

const handleReset = () => {
  searchForm.name = ''
  searchForm.type = null
  searchForm.status = null
  handleSearch()
}

const handleSizeChange = (size) => {
  pagination.pageSize = size
  loadCouponList()
}

const handleCurrentChange = (page) => {
  pagination.pageNo = page
  loadCouponList()
}

const resetForm = () => {
  couponForm.id = null
  couponForm.name = ''
  couponForm.type = 1
  couponForm.minOrderAmount = 0
  couponForm.amount = 0
  couponForm.discount = 0
  couponForm.totalCount = 100
  couponForm.startTime = ''
  couponForm.endTime = ''
  couponForm.description = ''
  couponForm.status = 0
}

const handleAdd = () => {
  resetForm()
  isEdit.value = false
  dialogTitle.value = '新增优惠券'
  dialogVisible.value = true
}

const handleEdit = (row) => {
  resetForm()
  isEdit.value = true
  dialogTitle.value = '编辑优惠券'
  Object.assign(couponForm, row)
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!couponFormRef.value) return
  
  await couponFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        let res
        // 创建提交数据，确保正确传递amount或discount
        const submitData = {
          ...couponForm
        }
        
        // 根据类型设置正确的字段
        if (couponForm.type === 1) {
          // 满减券：使用amount，清空discount
          submitData.amount = couponForm.amount
          submitData.discount = null
        } else {
          // 折扣券：使用discount，清空amount
          submitData.discount = couponForm.discount
          submitData.amount = null
        }
        
        if (isEdit.value) {
          res = await updateCoupon(submitData)
        } else {
          res = await addCoupon(submitData)
        }
        if (res.code === 20000) {
          ElMessage.success(isEdit.value ? '修改成功' : '添加成功')
          dialogVisible.value = false
          loadCouponList()
        } else {
          ElMessage.error(res.message || '操作失败')
        }
      } catch (error) {
        ElMessage.error('操作失败')
      }
    }
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该优惠券吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await deleteCoupon(row.id)
      if (res.code === 20000) {
        ElMessage.success('删除成功')
        loadCouponList()
      } else {
        ElMessage.error(res.message || '删除失败')
      }
    } catch (error) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

onMounted(() => {
  loadCouponList()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
