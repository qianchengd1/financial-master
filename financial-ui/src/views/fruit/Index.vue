<template>
  <div class="app-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>水果管理</span>
          <el-button type="primary" @click="handleAdd">新增水果</el-button>
        </div>
      </template>
      
      <!-- 搜索表单 -->
      <el-form :model="searchForm" label-width="80px" inline>
        <el-form-item label="水果名称">
          <el-input v-model="searchForm.name" placeholder="请输入水果名称"></el-input>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="上架" :value="1"></el-option>
            <el-option label="下架" :value="0"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      
      <!-- 水果列表 -->
      <el-table :data="fruitList" border style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column prop="name" label="水果名称"></el-table-column>
        <el-table-column prop="variety" label="品种"></el-table-column>
        <el-table-column prop="price" label="单价（元/斤）">
          <template #default="scope">
            ¥{{ scope.row.price }}
          </template>
        </el-table-column>
        <el-table-column prop="stock" label="库存（斤）"></el-table-column>
        <el-table-column prop="season" label="采摘季节"></el-table-column>
        <el-table-column prop="status" label="状态">
          <template #default="scope">
            <el-tag v-if="scope.row.status === 1" type="success">上架</el-tag>
            <el-tag v-else type="info">下架</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280">
          <template #default="scope">
            <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button size="small" type="warning" @click="handleStock(scope.row)">库存</el-button>
            <el-button size="small" type="info" @click="handlePrice(scope.row)">调价</el-button>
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
    
    <!-- 水果表单弹窗 -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="600px">
      <el-form :model="fruitForm" :rules="rules" ref="fruitFormRef" label-width="100px">
        <el-form-item label="水果名称" prop="name">
          <el-input v-model="fruitForm.name" placeholder="请输入水果名称"></el-input>
        </el-form-item>
        <el-form-item label="品种" prop="variety">
          <el-input v-model="fruitForm.variety" placeholder="请输入品种"></el-input>
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="单价" prop="price">
              <el-input-number v-model="fruitForm.price" :precision="2" :min="0" style="width: 100%;"></el-input-number>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="库存" prop="stock">
              <el-input-number v-model="fruitForm.stock" :min="0" style="width: 100%;"></el-input-number>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="计量单位" prop="unit">
          <el-input v-model="fruitForm.unit" placeholder="例如：斤、个"></el-input>
        </el-form-item>
        <el-form-item label="采摘季节" prop="season">
          <el-input v-model="fruitForm.season" placeholder="例如：6月-9月"></el-input>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="fruitForm.description" type="textarea" :rows="3" placeholder="请输入水果描述"></el-input>
        </el-form-item>
        <el-form-item label="水果图片" prop="imageUrl">
          <el-upload
           class="avatar-uploader"
           action="/api/common/upload"
           :show-file-list="false"
           :on-success="handleAvatarSuccess"
           :on-error="handleAvatarError"
           :before-upload="beforeAvatarUpload"
           :timeout="300000" <!-- 5分钟超时 -->
         >
            <img v-if="fruitForm.imageUrl" :src="fruitForm.imageUrl" class="avatar" />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="fruitForm.status">
            <el-radio :label="1">上架</el-radio>
            <el-radio :label="0">下架</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 库存调整弹窗 -->
    <el-dialog title="库存调整" v-model="stockDialogVisible" width="400px">
      <el-form :model="stockForm" label-width="100px">
        <el-form-item label="水果名称">
          <el-input v-model="stockForm.name" disabled></el-input>
        </el-form-item>
        <el-form-item label="当前库存">
          <el-input :value="stockForm.currentStock + ' 斤'" disabled></el-input>
        </el-form-item>
        <el-form-item label="调整类型">
          <el-radio-group v-model="stockForm.type">
            <el-radio label="add">增加</el-radio>
            <el-radio label="reduce">减少</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="调整数量">
          <el-input-number v-model="stockForm.quantity" :min="0" style="width: 100%;"></el-input-number>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="stockDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleStockSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 价格调整弹窗 -->
    <el-dialog title="价格调整" v-model="priceDialogVisible" width="400px">
      <el-form :model="priceForm" label-width="100px">
        <el-form-item label="水果名称">
          <el-input v-model="priceForm.name" disabled></el-input>
        </el-form-item>
        <el-form-item label="当前价格">
          <el-input :value="'¥' + priceForm.currentPrice + '/斤'" disabled></el-input>
        </el-form-item>
        <el-form-item label="新价格">
          <el-input-number v-model="priceForm.newPrice" :precision="2" :min="0" style="width: 100%;"></el-input-number>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="priceDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handlePriceSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getFruitList, addFruit, updateFruit, deleteFruit, updateStock, updatePrice } from '../../api/fruit'

const loading = ref(false)
const dialogVisible = ref(false)
const stockDialogVisible = ref(false)
const priceDialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const fruitFormRef = ref(null)

// 搜索表单
const searchForm = reactive({
  name: '',
  status: null
})

// 分页
const pagination = reactive({
  pageNo: 1,
  pageSize: 10,
  total: 0
})

// 水果列表
const fruitList = ref([])

// 水果表单
const fruitForm = reactive({
  id: null,
  name: '',
  variety: '',
  price: null,
  stock: null,
  unit: '斤',
  season: '',
  description: '',
  imageUrl: '',
  status: 1
})

// 库存调整表单
const stockForm = reactive({
  id: null,
  name: '',
  currentStock: 0,
  type: 'add',
  quantity: 0
})

// 价格调整表单
const priceForm = reactive({
  id: null,
  name: '',
  currentPrice: 0,
  newPrice: 0
})

const rules = {
  name: [
    { required: true, message: '请输入水果名称', trigger: 'blur' }
  ],
  price: [
    { required: true, message: '请输入单价', trigger: 'blur' }
  ],
  stock: [
    { required: true, message: '请输入库存', trigger: 'blur' }
  ]
}

const loadFruitList = async () => {
  loading.value = true
  try {
    const params = {
      pageNo: pagination.pageNo,
      pageSize: pagination.pageSize,
      name: searchForm.name || undefined,
      status: searchForm.status
    }
    const res = await getFruitList(params)
    if (res.code === 20000) {
      fruitList.value = res.data.records || []
      pagination.total = res.data.total || 0
    }
  } catch (error) {
    console.error('加载水果列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.pageNo = 1
  loadFruitList()
}

const handleReset = () => {
  searchForm.name = ''
  searchForm.status = null
  handleSearch()
}

const handleSizeChange = (size) => {
  pagination.pageSize = size
  loadFruitList()
}

const handleCurrentChange = (page) => {
  pagination.pageNo = page
  loadFruitList()
}

const resetForm = () => {
  fruitForm.id = null
  fruitForm.name = ''
  fruitForm.variety = ''
  fruitForm.price = null
  fruitForm.stock = null
  fruitForm.unit = '斤'
  fruitForm.season = ''
  fruitForm.description = ''
  fruitForm.imageUrl = ''
  fruitForm.status = 1
}

const handleAdd = () => {
  resetForm()
  isEdit.value = false
  dialogTitle.value = '新增水果'
  dialogVisible.value = true
}

const handleEdit = (row) => {
  resetForm()
  isEdit.value = true
  dialogTitle.value = '编辑水果'
  Object.assign(fruitForm, row)
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!fruitFormRef.value) return
  
  await fruitFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        let res
        if (isEdit.value) {
          res = await updateFruit(fruitForm)
        } else {
          res = await addFruit(fruitForm)
        }
        if (res.code === 20000) {
          ElMessage.success(isEdit.value ? '修改成功' : '添加成功')
          dialogVisible.value = false
          loadFruitList()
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
  ElMessageBox.confirm('确定要删除该水果吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await deleteFruit(row.id)
      if (res.code === 20000) {
        ElMessage.success('删除成功')
        loadFruitList()
      } else {
        ElMessage.error(res.message || '删除失败')
      }
    } catch (error) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

const handleStock = (row) => {
  stockForm.id = row.id
  stockForm.name = row.name
  stockForm.currentStock = row.stock
  stockForm.type = 'add'
  stockForm.quantity = 0
  stockDialogVisible.value = true
}

const handleStockSubmit = async () => {
  try {
    const newStock = stockForm.type === 'add' 
      ? stockForm.currentStock + stockForm.quantity 
      : stockForm.currentStock - stockForm.quantity
    
    if (newStock < 0) {
      ElMessage.error('库存不能为负数')
      return
    }

    const res = await updateStock({
      id: stockForm.id,
      stock: newStock
    })
    if (res.code === 20000) {
      ElMessage.success('库存调整成功')
      stockDialogVisible.value = false
      loadFruitList()
    } else {
      ElMessage.error(res.message || '库存调整失败')
    }
  } catch (error) {
    ElMessage.error('库存调整失败')
  }
}

const handlePrice = (row) => {
  priceForm.id = row.id
  priceForm.name = row.name
  priceForm.currentPrice = row.price
  priceForm.newPrice = row.price
  priceDialogVisible.value = true
}

const handlePriceSubmit = async () => {
  try {
    const res = await updatePrice({
      id: priceForm.id,
      price: priceForm.newPrice
    })
    if (res.code === 20000) {
      ElMessage.success('价格调整成功')
      priceDialogVisible.value = false
      loadFruitList()
    } else {
      ElMessage.error(res.message || '价格调整失败')
    }
  } catch (error) {
    ElMessage.error('价格调整失败')
  }
}

// 图片上传成功回调
const handleAvatarSuccess = (response) => {
  if (response.code === 20000) {
    fruitForm.imageUrl = response.data
    ElMessage.success('图片上传成功')
  } else {
    ElMessage.error(response.message || '图片上传失败')
  }
}

// 图片上传失败回调
const handleAvatarError = (error, file, fileList) => {
  console.error('图片上传失败:', error)
  ElMessage.error('图片上传失败: ' + (error.message || '未知错误'))
}

// 图片上传前校验
const beforeAvatarUpload = (file) => {
  console.log('beforeAvatarUpload called with file:', file)
  // 更严格的类型检查
  const isJPG = (file.type && (file.type === 'image/jpeg' || file.type === 'image/png')) || false
  const isLt10M = (file.size && file.size / 1024 / 1024 < 10) || false
  
  console.log('File type:', file.type, 'Size:', file.size, 'isJPG:', isJPG, 'isLt10M:', isLt10M)

  if (!isJPG) {
    ElMessage.error('上传图片只能是 JPG/PNG 格式!')
    return false
  }
  if (!isLt10M) {
    ElMessage.error('上传图片大小不能超过 10MB!')
    return false
  }
  return true
}

onMounted(() => {
  loadFruitList()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.avatar-uploader .avatar {
  width: 178px;
  height: 178px;
  display: block;
}

.avatar-uploader .el-upload {
  border: 1px dashed var(--el-border-color);
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: var(--el-transition-duration-fast);
}

.avatar-uploader .el-upload:hover {
  border-color: var(--el-color-primary);
}

.el-icon.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 178px;
  height: 178px;
  text-align: center;
}
</style>
