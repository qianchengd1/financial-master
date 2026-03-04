<template>
  <div class="app-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>银行卡管理</span>
          <el-button type="primary" @click="handleAdd">新增银行卡</el-button>
        </div>
      </template>
      
      <!-- 搜索表单 -->
      <el-form :model="searchForm" label-width="80px" inline>
        <el-form-item label="卡号">
          <el-input v-model="searchForm.cardNo" placeholder="请输入卡号"></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      
      <!-- 银行卡列表 -->
      <el-table :data="cardList" border style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column prop="cardNo" label="银行卡号"></el-table-column>
        <el-table-column prop="cardType" label="所属银行"></el-table-column>
        <el-table-column prop="balance" label="账户余额">
          <template #default="scope">
            <span style="color: #409EFF; font-weight: bold;">¥ {{ scope.row.balance }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="cardAddress" label="开卡网点"></el-table-column>
        <el-table-column prop="createTime" label="开卡时间"></el-table-column>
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
    
    <!-- 银行卡表单弹窗 -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="500px">
      <el-form :model="cardForm" :rules="rules" ref="cardFormRef" label-width="100px">
        <el-form-item label="银行卡号" prop="cardNo">
          <el-input v-model="cardForm.cardNo" placeholder="请输入银行卡号"></el-input>
        </el-form-item>
        <el-form-item label="所属银行" prop="cardType">
          <el-select v-model="cardForm.cardType" placeholder="请选择银行">
            <el-option label="中国工商银行" value="中国工商银行"></el-option>
            <el-option label="中国建设银行" value="中国建设银行"></el-option>
            <el-option label="中国农业银行" value="中国农业银行"></el-option>
            <el-option label="中国银行" value="中国银行"></el-option>
            <el-option label="交通银行" value="交通银行"></el-option>
            <el-option label="招商银行" value="招商银行"></el-option>
            <el-option label="中信银行" value="中信银行"></el-option>
            <el-option label="其他" value="其他"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="账户余额" prop="balance">
          <el-input-number v-model="cardForm.balance" :min="0" :precision="2"></el-input-number>
        </el-form-item>
        <el-form-item label="开卡网点" prop="cardAddress">
          <el-input v-model="cardForm.cardAddress" placeholder="请输入开卡网点"></el-input>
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
import { getCardList, addCard, updateCard, deleteCard } from '../../api/card'

const loading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const cardFormRef = ref(null)

// 搜索表单
const searchForm = reactive({
  cardNo: ''
})

// 分页
const pagination = reactive({
  pageNo: 1,
  pageSize: 10,
  total: 0
})

// 银行卡列表
const cardList = ref([])

// 银行卡表单
const cardForm = reactive({
  id: null,
  cardNo: '',
  cardType: '',
  balance: 0,
  cardAddress: ''
})

// 表单验证规则
const rules = {
  cardNo: [{ required: true, message: '请输入银行卡号', trigger: 'blur' }],
  cardType: [{ required: true, message: '请选择所属银行', trigger: 'change' }],
  balance: [{ required: true, message: '请输入账户余额', trigger: 'blur' }],
  cardAddress: [{ required: true, message: '请输入开卡网点', trigger: 'blur' }]
}

// 获取银行卡列表
const fetchCardList = async () => {
  loading.value = true
  try {
    const params = {
      ...searchForm,
      pageNo: pagination.pageNo,
      pageSize: pagination.pageSize
    }
    const res = await getCardList(params)
    if (res.code === 20000) {
      cardList.value = res.data.rows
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
  fetchCardList()
}

// 重置
const handleReset = () => {
  searchForm.cardNo = ''
  pagination.pageNo = 1
  fetchCardList()
}

// 新增银行卡
const handleAdd = () => {
  dialogTitle.value = '新增银行卡'
  isEdit.value = false
  Object.assign(cardForm, {
    id: null,
    cardNo: '',
    cardType: '',
    balance: 0,
    cardAddress: ''
  })
  dialogVisible.value = true
}

// 编辑银行卡
const handleEdit = (row) => {
  dialogTitle.value = '编辑银行卡'
  isEdit.value = true
  Object.assign(cardForm, row)
  dialogVisible.value = true
}

// 删除银行卡
const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该银行卡吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await deleteCard(row.id)
      if (res.code === 20000) {
        ElMessage.success('删除成功')
        fetchCardList()
      }
    } catch (error) {
      console.error(error)
    }
  }).catch(() => {})
}

// 提交表单
const handleSubmit = () => {
  if (!cardFormRef.value) return
  cardFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        let res
        if (isEdit.value) {
          res = await updateCard(cardForm)
        } else {
          res = await addCard(cardForm)
        }
        if (res.code === 20000) {
          ElMessage.success(isEdit.value ? '编辑成功' : '新增成功')
          dialogVisible.value = false
          fetchCardList()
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
  fetchCardList()
}

const handleCurrentChange = (val) => {
  pagination.pageNo = val
  fetchCardList()
}

onMounted(() => {
  fetchCardList()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>