<template>
  <div class="app-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>备忘录</span>
          <el-button type="primary" @click="handleAdd">新增备忘录</el-button>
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
      
      <!-- 备忘录列表 -->
      <el-table :data="noteList" border style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column prop="theme" label="备忘录主题"></el-table-column>
        <el-table-column prop="content" label="备忘录内容"></el-table-column>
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
    
    <!-- 备忘录表单弹窗 -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="500px">
      <el-form :model="noteForm" :rules="rules" ref="noteFormRef" label-width="100px">
        <el-form-item label="备忘录主题" prop="theme">
          <el-input v-model="noteForm.theme" placeholder="请输入备忘录主题"></el-input>
        </el-form-item>
        <el-form-item label="备忘录内容" prop="content">
          <el-input v-model="noteForm.content" type="textarea" placeholder="请输入备忘录内容" rows="4"></el-input>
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
import { getNoteList, addNote, updateNote, deleteNote } from '../../api/goal'

const loading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const noteFormRef = ref(null)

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

// 备忘录列表
const noteList = ref([])

// 备忘录表单
const noteForm = reactive({
  id: null,
  theme: '',
  content: ''
})

// 表单验证规则
const rules = {
  theme: [{ required: true, message: '请输入备忘录主题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入备忘录内容', trigger: 'blur' }]
}

// 获取备忘录列表
const fetchNoteList = async () => {
  loading.value = true
  try {
    const params = {
      ...searchForm,
      pageNo: pagination.pageNo,
      pageSize: pagination.pageSize
    }
    const res = await getNoteList(params)
    if (res.code === 20000) {
      noteList.value = res.data.rows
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
  fetchNoteList()
}

// 重置
const handleReset = () => {
  searchForm.theme = ''
  pagination.pageNo = 1
  fetchNoteList()
}

// 新增备忘录
const handleAdd = () => {
  dialogTitle.value = '新增备忘录'
  isEdit.value = false
  Object.assign(noteForm, {
    id: null,
    theme: '',
    content: ''
  })
  dialogVisible.value = true
}

// 编辑备忘录
const handleEdit = (row) => {
  dialogTitle.value = '编辑备忘录'
  isEdit.value = true
  Object.assign(noteForm, row)
  dialogVisible.value = true
}

// 删除备忘录
const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该备忘录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await deleteNote(row.id)
      if (res.code === 20000) {
        ElMessage.success('删除成功')
        fetchNoteList()
      }
    } catch (error) {
      console.error(error)
    }
  }).catch(() => {})
}

// 提交表单
const handleSubmit = () => {
  if (!noteFormRef.value) return
  noteFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        let res
        if (isEdit.value) {
          res = await updateNote(noteForm)
        } else {
          res = await addNote(noteForm)
        }
        if (res.code === 20000) {
          ElMessage.success(isEdit.value ? '编辑成功' : '新增成功')
          dialogVisible.value = false
          fetchNoteList()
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
  fetchNoteList()
}

const handleCurrentChange = (val) => {
  pagination.pageNo = val
  fetchNoteList()
}

onMounted(() => {
  fetchNoteList()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>