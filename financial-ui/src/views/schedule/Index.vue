<template>
  <div class="app-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>预约管理</span>
          <el-button type="primary" @click="handleAdd">新增预约配置</el-button>
        </div>
      </template>
      
      <!-- 搜索表单 -->
      <el-form :model="searchForm" label-width="80px" inline>
        <el-form-item label="日期范围">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
          ></el-date-picker>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="可预约" :value="1"></el-option>
            <el-option label="不可预约" :value="0"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      
      <!-- 预约列表 -->
      <el-table :data="scheduleList" border style="width: 100%" v-loading="loading">
        <el-table-column prop="date" label="日期" width="120"></el-table-column>
        <el-table-column prop="maxCapacity" label="最大接待人数" width="130"></el-table-column>
        <el-table-column prop="bookedCount" label="已预约人数" width="130"></el-table-column>
        <el-table-column label="剩余名额" width="130">
          <template #default="scope">
            <span :style="{ color: getRemainingColor(scope.row) }">
              {{ scope.row.maxCapacity - scope.row.bookedCount }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag v-if="scope.row.status === 1" type="success">可预约</el-tag>
            <el-tag v-else type="info">不可预约</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" show-overflow-tooltip></el-table-column>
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
    
    <!-- 预约表单弹窗 -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="500px">
      <el-form :model="scheduleForm" :rules="rules" ref="scheduleFormRef" label-width="120px">
        <el-form-item label="日期" prop="date">
          <el-date-picker
            v-model="scheduleForm.date"
            type="date"
            placeholder="选择日期"
            value-format="YYYY-MM-DD"
            style="width: 100%;"
          ></el-date-picker>
        </el-form-item>
        <el-form-item label="最大接待人数" prop="maxCapacity">
          <el-input-number v-model="scheduleForm.maxCapacity" :min="1" style="width: 100%;"></el-input-number>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="scheduleForm.status">
            <el-radio :label="1">可预约</el-radio>
            <el-radio :label="0">不可预约</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="scheduleForm.remark" type="textarea" :rows="3" placeholder="请输入备注"></el-input>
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
import { getScheduleList, addSchedule, updateSchedule, deleteSchedule } from '../../api/schedule'

const loading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const scheduleFormRef = ref(null)
const dateRange = ref([])

// 搜索表单
const searchForm = reactive({
  startDate: '',
  endDate: '',
  status: null
})

// 分页
const pagination = reactive({
  pageNo: 1,
  pageSize: 10,
  total: 0
})

// 预约列表
const scheduleList = ref([])

// 预约表单
const scheduleForm = reactive({
  id: null,
  date: '',
  maxCapacity: 50,
  bookedCount: 0,
  status: 1,
  remark: ''
})

const rules = {
  date: [
    { required: true, message: '请选择日期', trigger: 'change' }
  ],
  maxCapacity: [
    { required: true, message: '请输入最大接待人数', trigger: 'blur' }
  ]
}

const getRemainingColor = (row) => {
  const remaining = row.maxCapacity - row.bookedCount
  if (remaining <= 0) return '#f56c6c'
  if (remaining < 10) return '#e6a23c'
  return '#67c23a'
}

const loadScheduleList = async () => {
  loading.value = true
  try {
    const params = {
      pageNo: pagination.pageNo,
      pageSize: pagination.pageSize,
      startDate: dateRange.value?.[0] || undefined,
      endDate: dateRange.value?.[1] || undefined,
      status: searchForm.status
    }
    const res = await getScheduleList(params)
    if (res.code === 20000) {
      scheduleList.value = res.data.records || []
      pagination.total = res.data.total || 0
    }
  } catch (error) {
    console.error('加载预约列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.pageNo = 1
  loadScheduleList()
}

const handleReset = () => {
  dateRange.value = []
  searchForm.status = null
  handleSearch()
}

const handleSizeChange = (size) => {
  pagination.pageSize = size
  loadScheduleList()
}

const handleCurrentChange = (page) => {
  pagination.pageNo = page
  loadScheduleList()
}

const resetForm = () => {
  scheduleForm.id = null
  scheduleForm.date = ''
  scheduleForm.maxCapacity = 50
  scheduleForm.bookedCount = 0
  scheduleForm.status = 1
  scheduleForm.remark = ''
}

const handleAdd = () => {
  resetForm()
  isEdit.value = false
  dialogTitle.value = '新增预约配置'
  dialogVisible.value = true
}

const handleEdit = (row) => {
  resetForm()
  isEdit.value = true
  dialogTitle.value = '编辑预约配置'
  Object.assign(scheduleForm, row)
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!scheduleFormRef.value) return
  
  await scheduleFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        let res
        if (isEdit.value) {
          res = await updateSchedule(scheduleForm)
        } else {
          res = await addSchedule(scheduleForm)
        }
        if (res.code === 20000) {
          ElMessage.success(isEdit.value ? '修改成功' : '添加成功')
          dialogVisible.value = false
          loadScheduleList()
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
  ElMessageBox.confirm('确定要删除该预约配置吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await deleteSchedule(row.id)
      if (res.code === 20000) {
        ElMessage.success('删除成功')
        loadScheduleList()
      } else {
        ElMessage.error(res.message || '删除失败')
      }
    } catch (error) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

onMounted(() => {
  loadScheduleList()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
