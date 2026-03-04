<template>
  <div class="app-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>公告管理</span>
          <el-button type="primary" @click="handleAdd">新增公告</el-button>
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
      
      <!-- 公告列表 -->
      <el-table :data="noticeList" border style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column prop="theme" label="公告主题"></el-table-column>
        <el-table-column prop="issueTime" label="发布时间"></el-table-column>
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
    
    <!-- 公告表单弹窗 -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="500px">
      <el-form :model="noticeForm" :rules="rules" ref="noticeFormRef" label-width="100px">
        <el-form-item label="公告主题" prop="theme">
          <el-input v-model="noticeForm.theme" placeholder="请输入公告主题"></el-input>
        </el-form-item>
        <el-form-item label="发布时间" prop="issueTime">
          <el-date-picker v-model="noticeForm.issueTime" type="datetime" placeholder="选择发布时间"></el-date-picker>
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
import { getNoticeList, addNotice, updateNotice, deleteNotice } from '../../api/notice'

const loading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const noticeFormRef = ref(null)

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

// 公告列表
const noticeList = ref([])

// 公告表单
const noticeForm = reactive({
  id: null,
  theme: '',
  issueTime: ''
})

// 表单验证规则
const rules = {
  theme: [{ required: true, message: '请输入公告主题', trigger: 'blur' }],
  issueTime: [{ required: true, message: '请选择发布时间', trigger: 'change' }]
}

// 获取公告列表
const fetchNoticeList = async () => {
  loading.value = true
  try {
    const params = {
      ...searchForm,
      pageNo: pagination.pageNo,
      pageSize: pagination.pageSize
    }
    const res = await getNoticeList(params)
    if (res.code === 20000) {
      noticeList.value = res.data.rows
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
  fetchNoticeList()
}

// 重置
const handleReset = () => {
  searchForm.theme = ''
  pagination.pageNo = 1
  fetchNoticeList()
}

// 新增公告
const handleAdd = () => {
  dialogTitle.value = '新增公告'
  isEdit.value = false
  Object.assign(noticeForm, {
    id: null,
    theme: '',
    issueTime: ''
  })
  dialogVisible.value = true
}

// 编辑公告
const handleEdit = (row) => {
  dialogTitle.value = '编辑公告'
  isEdit.value = true
  Object.assign(noticeForm, row)
  dialogVisible.value = true
}

// 删除公告
const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该公告吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await deleteNotice(row.id)
      if (res.code === 20000) {
        ElMessage.success('删除成功')
        fetchNoticeList()
      }
    } catch (error) {
      console.error(error)
    }
  }).catch(() => {})
}

// 提交表单
const handleSubmit = () => {
  if (!noticeFormRef.value) return
  noticeFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        let res
        if (isEdit.value) {
          res = await updateNotice(noticeForm)
        } else {
          res = await addNotice(noticeForm)
        }
        if (res.code === 20000) {
          ElMessage.success(isEdit.value ? '编辑成功' : '新增成功')
          dialogVisible.value = false
          fetchNoticeList()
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
  fetchNoticeList()
}

const handleCurrentChange = (val) => {
  pagination.pageNo = val
  fetchNoticeList()
}

onMounted(() => {
  fetchNoticeList()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>