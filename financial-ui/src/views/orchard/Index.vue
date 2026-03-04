<template>
  <div class="app-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>果园信息管理</span>
        </div>
      </template>
      
      <el-form :model="orchardForm" :rules="rules" ref="orchardFormRef" label-width="120px" v-loading="loading">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="果园名称" prop="name">
              <el-input v-model="orchardForm.name" placeholder="请输入果园名称"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="phone">
              <el-input v-model="orchardForm.phone" placeholder="请输入联系电话"></el-input>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="详细地址" prop="address">
          <el-input v-model="orchardForm.address" placeholder="请输入详细地址"></el-input>
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="经度" prop="longitude">
              <el-input-number v-model="orchardForm.longitude" :precision="6" :step="0.0001" :min="-180" :max="180" style="width: 100%;"></el-input-number>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="纬度" prop="latitude">
              <el-input-number v-model="orchardForm.latitude" :precision="6" :step="0.0001" :min="-90" :max="90" style="width: 100%;"></el-input-number>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="营业时间" prop="openTime">
          <el-input v-model="orchardForm.openTime" placeholder="例如：08:00-18:00"></el-input>
        </el-form-item>

        <el-form-item label="果园介绍" prop="description">
          <el-input v-model="orchardForm.description" type="textarea" :rows="4" placeholder="请输入果园介绍"></el-input>
        </el-form-item>

        <el-form-item label="交通指南" prop="trafficGuide">
          <el-input v-model="orchardForm.trafficGuide" type="textarea" :rows="3" placeholder="请输入交通指南"></el-input>
        </el-form-item>

        <el-form-item label="温馨提示" prop="notice">
          <el-input v-model="orchardForm.notice" type="textarea" :rows="3" placeholder="请输入温馨提示"></el-input>
        </el-form-item>

        <el-form-item label="营业状态" prop="status">
          <el-radio-group v-model="orchardForm.status">
            <el-radio :label="1">营业中</el-radio>
            <el-radio :label="0">休园中</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSubmit">保存信息</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getOrchard, updateOrchard } from '../../api/orchard'

const loading = ref(false)
const orchardFormRef = ref(null)

const orchardForm = reactive({
  id: null,
  name: '',
  address: '',
  longitude: null,
  latitude: null,
  phone: '',
  openTime: '',
  description: '',
  images: '',
  trafficGuide: '',
  notice: '',
  status: 1
})

const rules = {
  name: [
    { required: true, message: '请输入果园名称', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ],
  address: [
    { required: true, message: '请输入详细地址', trigger: 'blur' }
  ],
  openTime: [
    { required: true, message: '请输入营业时间', trigger: 'blur' }
  ]
}

const loadOrchardInfo = async () => {
  loading.value = true
  try {
    const res = await getOrchard()
    if (res.code === 20000 && res.data) {
      Object.assign(orchardForm, res.data)
    }
  } catch (error) {
    console.error('加载果园信息失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSubmit = async () => {
  if (!orchardFormRef.value) return
  
  await orchardFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const res = await updateOrchard(orchardForm)
        if (res.code === 20000) {
          ElMessage.success('保存成功')
        } else {
          ElMessage.error(res.message || '保存失败')
        }
      } catch (error) {
        ElMessage.error('保存失败')
      } finally {
        loading.value = false
      }
    }
  })
}

const handleReset = () => {
  loadOrchardInfo()
}

onMounted(() => {
  loadOrchardInfo()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
