<template>
  <div class="app-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>评论管理</span>
        </div>
      </template>
      
      <!-- 搜索表单 -->
      <el-form :model="searchForm" label-width="80px" inline>
        <el-form-item label="用户名">
          <el-input v-model="searchForm.userName" placeholder="请输入用户名"></el-input>
        </el-form-item>
        <el-form-item label="评分">
          <el-select v-model="searchForm.rating" placeholder="请选择评分" clearable>
            <el-option label="1星" :value="1"></el-option>
            <el-option label="2星" :value="2"></el-option>
            <el-option label="3星" :value="3"></el-option>
            <el-option label="4星" :value="4"></el-option>
            <el-option label="5星" :value="5"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="审核状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="待审核" :value="0"></el-option>
            <el-option label="已通过" :value="1"></el-option>
            <el-option label="已拒绝" :value="2"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      
      <!-- 评论列表 -->
      <el-table :data="commentList" border style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column prop="userName" label="用户名" width="120"></el-table-column>
        <el-table-column prop="orderNo" label="订单号" width="180"></el-table-column>
        <el-table-column prop="rating" label="评分" width="160">
          <template #default="scope">
            <el-rate v-model="scope.row.rating" disabled></el-rate>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="评论内容" show-overflow-tooltip></el-table-column>
        <el-table-column prop="status" label="审核状态" width="100">
          <template #default="scope">
            <el-tag v-if="scope.row.status === 0" type="warning">待审核</el-tag>
            <el-tag v-else-if="scope.row.status === 1" type="success">已通过</el-tag>
            <el-tag v-else type="danger">已拒绝</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="评论时间" width="160"></el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button size="small" @click="handleDetail(scope.row)">详情</el-button>
            <el-button 
              v-if="scope.row.status === 0" 
              size="small" 
              type="success" 
              @click="handleApprove(scope.row)"
            >通过</el-button>
            <el-button 
              v-if="scope.row.status === 0" 
              size="small" 
              type="danger" 
              @click="handleReject(scope.row)"
            >拒绝</el-button>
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
    
    <!-- 评论详情弹窗 -->
    <el-dialog title="评论详情" v-model="detailDialogVisible" width="600px">
      <el-descriptions :column="1" border v-if="currentComment">
        <el-descriptions-item label="用户名">{{ currentComment.userName }}</el-descriptions-item>
        <el-descriptions-item label="订单号">{{ currentComment.orderNo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="评分">
          <el-rate v-model="currentComment.rating" disabled></el-rate>
        </el-descriptions-item>
        <el-descriptions-item label="评论内容">{{ currentComment.content }}</el-descriptions-item>
        <el-descriptions-item label="评论图片" v-if="currentComment.images">
          <div class="image-list">
            <el-image
              v-for="(img, index) in parseImages(currentComment.images)"
              :key="index"
              :src="img"
              :preview-src-list="parseImages(currentComment.images)"
              style="width: 100px; height: 100px; margin-right: 10px;"
              fit="cover"
            />
          </div>
        </el-descriptions-item>
        <el-descriptions-item label="审核状态">
          <el-tag v-if="currentComment.status === 0" type="warning">待审核</el-tag>
          <el-tag v-else-if="currentComment.status === 1" type="success">已通过</el-tag>
          <el-tag v-else type="danger">已拒绝</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="管理员回复" v-if="currentComment.reply">
          {{ currentComment.reply }}
        </el-descriptions-item>
        <el-descriptions-item label="评论时间">{{ currentComment.createTime }}</el-descriptions-item>
      </el-descriptions>
      
      <!-- 回复表单 -->
      <div v-if="currentComment && currentComment.status === 1 && !currentComment.reply" style="margin-top: 20px;">
        <el-divider>管理员回复</el-divider>
        <el-input v-model="replyContent" type="textarea" :rows="3" placeholder="请输入回复内容"></el-input>
        <el-button type="primary" style="margin-top: 10px;" @click="handleReply">提交回复</el-button>
      </div>
      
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
import { getCommentList, approveComment, rejectComment, replyComment } from '../../api/comment'

const loading = ref(false)
const detailDialogVisible = ref(false)
const currentComment = ref(null)
const replyContent = ref('')

// 搜索表单
const searchForm = reactive({
  userName: '',
  rating: null,
  status: null
})

// 分页
const pagination = reactive({
  pageNo: 1,
  pageSize: 10,
  total: 0
})

// 评论列表
const commentList = ref([])

const parseImages = (imagesStr) => {
  try {
    return JSON.parse(imagesStr) || []
  } catch {
    return []
  }
}

const loadCommentList = async () => {
  loading.value = true
  try {
    const params = {
      pageNo: pagination.pageNo,
      pageSize: pagination.pageSize,
      userName: searchForm.userName || undefined,
      rating: searchForm.rating,
      status: searchForm.status
    }
    const res = await getCommentList(params)
    if (res.code === 20000) {
      commentList.value = res.data.records || []
      pagination.total = res.data.total || 0
    }
  } catch (error) {
    console.error('加载评论列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.pageNo = 1
  loadCommentList()
}

const handleReset = () => {
  searchForm.userName = ''
  searchForm.rating = null
  searchForm.status = null
  handleSearch()
}

const handleSizeChange = (size) => {
  pagination.pageSize = size
  loadCommentList()
}

const handleCurrentChange = (page) => {
  pagination.pageNo = page
  loadCommentList()
}

const handleDetail = (row) => {
  currentComment.value = { ...row }
  replyContent.value = ''
  detailDialogVisible.value = true
}

const handleApprove = (row) => {
  ElMessageBox.confirm('确定通过该评论？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await approveComment(row.id)
      if (res.code === 20000) {
        ElMessage.success('审核通过')
        loadCommentList()
      } else {
        ElMessage.error(res.message || '操作失败')
      }
    } catch (error) {
      ElMessage.error('操作失败')
    }
  }).catch(() => {})
}

const handleReject = (row) => {
  ElMessageBox.confirm('确定拒绝该评论？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await rejectComment(row.id)
      if (res.code === 20000) {
        ElMessage.success('已拒绝')
        loadCommentList()
      } else {
        ElMessage.error(res.message || '操作失败')
      }
    } catch (error) {
      ElMessage.error('操作失败')
    }
  }).catch(() => {})
}

const handleReply = async () => {
  if (!replyContent.value.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }
  try {
    const res = await replyComment(currentComment.value.id, { reply: replyContent.value })
    if (res.code === 20000) {
      ElMessage.success('回复成功')
      detailDialogVisible.value = false
      loadCommentList()
    } else {
      ElMessage.error(res.message || '回复失败')
    }
  } catch (error) {
    ElMessage.error('回复失败')
  }
}

onMounted(() => {
  loadCommentList()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.image-list {
  display: flex;
  flex-wrap: wrap;
}
</style>
