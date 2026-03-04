<template>
  <div class="app-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>理财目标</span>
          <el-button type="primary" @click="handleAdd">新增目标</el-button>
        </div>
      </template>
      
      <!-- 搜索表单 -->
      <el-form :model="searchForm" label-width="80px" inline>
        <el-form-item label="主题">
          <el-input v-model="searchForm.theme" placeholder="请输入主题"></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      
      <!-- 目标列表 -->
      <el-table :data="goalList" border style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column prop="theme" label="目标主题"></el-table-column>
        <el-table-column prop="content" label="目标内容"></el-table-column>
        <el-table-column prop="status" label="状态">
          <template #default="scope">
            <el-tag v-if="scope.row.status === 0" type="info">未开始</el-tag>
            <el-tag v-else-if="scope.row.status === 1" type="warning">进行中</el-tag>
            <el-tag v-else-if="scope.row.status === 2" type="success">已完成</el-tag>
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
    
    <!-- 目标表单弹窗 -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="500px">
      <el-form :model="goalForm" :rules="rules" ref="goalFormRef" label-width="100px">
        <el-form-item label="目标主题" prop="theme">
          <el-input v-model="goalForm.theme" placeholder="请输入目标主题"></el-input>
        </el-form-item>
        <el-form-item label="目标内容" prop="content">
          <el-input v-model="goalForm.content" type="textarea" placeholder="请输入目标内容" rows="4"></el-input>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="goalForm.status" placeholder="请选择状态">
            <el-option label="未开始" :value="0"></el-option>
            <el-option label="进行中" :value="1"></el-option>
            <el-option label="已完成" :value="2"></el-option>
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getGoalList, addGoal, updateGoal, deleteGoal } from '../../api/goal'

const loading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const goalFormRef = ref(null)

// 搜索表单
const searchForm = reactive({
  theme: ''
})

// 分页
const pagination = reactive({
  pageNo: 1,
  pageSize: 10,
  total: 0
})

// 目标列表
const goalList = ref([])

// 目标表单
const goalForm = reactive({
  id: null,
  theme: '',
  content: '',
  status: 0
})

// 表单验证规则
const rules = {
  theme: [{ required: true, message: '请输入目标主题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入目标内容', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

// 获取目标列表
const fetchGoalList = async () => {
  loading.value = true
  try {
    const params = {
      ...searchForm,
      pageNo: pagination.pageNo,
      pageSize: pagination.pageSize
    }
    const res = await getGoalList(params)
    if (res.code === 20000) {
      goalList.value = res.data.rows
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
  fetchGoalList()
}

// 重置
const handleReset = () => {
  searchForm.theme = ''
  pagination.pageNo = 1
  fetchGoalList()
}

// 新增目标
const handleAdd = () => {
  dialogTitle.value = '新增目标'
  isEdit.value = false
  Object.assign(goalForm, {
    id: null,
    theme: '',
    content: '',
    status: 0
  })
  dialogVisible.value = true
}

// 编辑目标
const handleEdit = (row) => {
  dialogTitle.value = '编辑目标'
  isEdit.value = true
  Object.assign(goalForm, row)
  dialogVisible.value = true
}

// 删除目标
const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该目标吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await deleteGoal(row.id)
      if (res.code === 20000) {
        ElMessage.success('删除成功')
        fetchGoalList()
      }
    } catch (error) {
      console.error(error)
    }
  }).catch(() => {})
}

// 提交表单
const handleSubmit = () => {
  if (!goalFormRef.value) return
  goalFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        let res
        if (isEdit.value) {
          res = await updateGoal(goalForm)
        } else {
          res = await addGoal(goalForm)
        }
        if (res.code === 20000) {
          ElMessage.success(isEdit.value ? '编辑成功' : '新增成功')
          dialogVisible.value = false
          fetchGoalList()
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
  fetchGoalList()
}

const handleCurrentChange = (val) => {
  pagination.pageNo = val
  fetchGoalList()
}

onMounted(() => {
  fetchGoalList()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>