<template>
  <div class="app-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>收入管理</span>
          <el-button type="primary" @click="handleAdd">新增收入</el-button>
        </div>
      </template>
      
      <!-- 搜索表单 -->
      <el-form :model="searchForm" label-width="80px" inline>
        <el-form-item label="主题">
          <el-input v-model="searchForm.theme" placeholder="请输入主题"></el-input>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="searchForm.reason" placeholder="请输入备注"></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      
      <!-- 收入列表 -->
      <el-table :data="billinList" border style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column prop="theme" label="收入主题"></el-table-column>
        <el-table-column prop="amount" label="收入金额">
          <template #default="scope">
            <span style="color: #67C23A;">+{{ scope.row.amount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="consumeDate" label="收入时间"></el-table-column>
        <el-table-column prop="consumeType" label="收入类型"></el-table-column>
        <el-table-column prop="reason" label="备注"></el-table-column>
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
    
    <!-- 收入表单弹窗 -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="500px">
      <el-form :model="billinForm" :rules="rules" ref="billinFormRef" label-width="100px">
        <el-form-item label="收入主题" prop="theme">
          <el-input v-model="billinForm.theme" placeholder="请输入收入主题"></el-input>
        </el-form-item>
        <el-form-item label="收入金额" prop="amount">
          <el-input-number v-model="billinForm.amount" :min="0" :precision="2"></el-input-number>
        </el-form-item>
        <el-form-item label="收入时间" prop="consumeDate">
          <el-date-picker v-model="billinForm.consumeDate" type="datetime" placeholder="选择收入时间"></el-date-picker>
        </el-form-item>
        <el-form-item label="收入类型" prop="consumeType">
          <el-select v-model="billinForm.consumeType" placeholder="请选择收入类型">
            <el-option label="工资" value="工资"></el-option>
            <el-option label="奖金" value="奖金"></el-option>
            <el-option label="投资收益" value="投资收益"></el-option>
            <el-option label="兼职收入" value="兼职收入"></el-option>
            <el-option label="其他" value="其他"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="备注" prop="reason">
          <el-input v-model="billinForm.reason" type="textarea" placeholder="请输入备注"></el-input>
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getBillinList, addBillin, updateBillin, deleteBillin } from '../../api/billin'

const loading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const billinFormRef = ref(null)

// 搜索表单
const searchForm = reactive({
  theme: '',
  reason: ''
})

// 分页
const pagination = reactive({
  pageNo: 1,
  pageSize: 10,
  total: 0
})

// 收入列表
const billinList = ref([])

// 收入表单
const billinForm = reactive({
  id: null,
  theme: '',
  amount: 0,
  consumeDate: '',
  consumeType: '',
  reason: ''
})

// 表单验证规则
const rules = {
  theme: [{ required: true, message: '请输入收入主题', trigger: 'blur' }],
  amount: [{ required: true, message: '请输入收入金额', trigger: 'blur' }],
  consumeDate: [{ required: true, message: '请选择收入时间', trigger: 'change' }],
  consumeType: [{ required: true, message: '请选择收入类型', trigger: 'change' }]
}

// 获取收入列表
const fetchBillinList = async () => {
  loading.value = true
  try {
    const params = {
      ...searchForm,
      pageNo: pagination.pageNo,
      pageSize: pagination.pageSize
    }
    const res = await getBillinList(params)
    if (res.code === 20000) {
      billinList.value = res.data.rows
      pagination.total = res.data.total
    }
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.pageNo = 1
  fetchBillinList()
}

// 重置
const handleReset = () => {
  searchForm.theme = ''
  searchForm.reason = ''
  pagination.pageNo = 1
  fetchBillinList()
}

// 新增收入
const handleAdd = () => {
  dialogTitle.value = '新增收入'
  isEdit.value = false
  Object.assign(billinForm, {
    id: null,
    theme: '',
    amount: 0,
    consumeDate: '',
    consumeType: '',
    reason: ''
  })
  dialogVisible.value = true
}

// 编辑收入
const handleEdit = (row) => {
  dialogTitle.value = '编辑收入'
  isEdit.value = true
  Object.assign(billinForm, row)
  dialogVisible.value = true
}

// 删除收入
const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该收入记录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await deleteBillin(row.id)
      if (res.code === 20000) {
        ElMessage.success('删除成功')
        fetchBillinList()
      }
    } catch (error) {
      console.error(error)
    }
  }).catch(() => {})
}

// 提交表单
const handleSubmit = () => {
  if (!billinFormRef.value) return
  billinFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        let res
        if (isEdit.value) {
          res = await updateBillin(billinForm)
        } else {
          res = await addBillin(billinForm)
        }
        if (res.code === 20000) {
          ElMessage.success(isEdit.value ? '编辑成功' : '新增成功')
          dialogVisible.value = false
          fetchBillinList()
        }
      } catch (error) {
        console.error(error)
      }
    }
  })
}

// 分页相关
const handleSizeChange = (val) => {
  pagination.pageSize = val
  fetchBillinList()
}

const handleCurrentChange = (val) => {
  pagination.pageNo = val
  fetchBillinList()
}

onMounted(() => {
  fetchBillinList()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>