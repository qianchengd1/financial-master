<template>
  <div class="login-container" :class="loginMode">
    <el-card class="login-card">
      <template #header>
        <div class="card-header">
          <div class="logo-text">{{ loginMode === 'admin' ? '乡村果园·管理后台' : '乡村果园·用户登录' }}</div>
          <h2>{{ loginMode === 'admin' ? '管理系统登录' : '欢迎回来' }}</h2>
          <p class="subtitle">{{ loginMode === 'admin' ? '管理员登录' : '用户登录' }}</p>
        </div>
      </template>
      <el-form :model="loginForm" :rules="rules" ref="loginFormRef" label-width="0px">
        <el-form-item prop="username">
          <el-input v-model="loginForm.username" placeholder="用户名" prefix-icon="User"></el-input>
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="loginForm.password" type="password" placeholder="密码" prefix-icon="Lock" show-password></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" style="width: 100%" @click="handleLogin" :loading="loading">
            {{ loginMode === 'admin' ? '登录' : '登录 / 注册' }}
          </el-button>
        </el-form-item>
        <el-form-item v-if="loginMode === 'user'">
          <div class="register-tip">
            <span>还没有账号？</span>
            <el-link type="primary" @click="showRegisterDialog">立即注册</el-link>
          </div>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 注册对话框 -->
    <el-dialog v-model="registerDialogVisible" title="用户注册" width="400px">
      <el-form :model="registerForm" :rules="registerRules" ref="registerFormRef" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="registerForm.username" placeholder="请输入用户名"></el-input>
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="registerForm.password" type="password" placeholder="请输入密码" show-password></el-input>
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="registerForm.confirmPassword" type="password" placeholder="请再次输入密码" show-password></el-input>
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="registerForm.phone" placeholder="请输入手机号"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="registerDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleRegister" :loading="registerLoading">注册</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '../store/user'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { register } from '../api/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const loginFormRef = ref(null)
const registerFormRef = ref(null)
const loading = ref(false)
const registerLoading = ref(false)
const registerDialogVisible = ref(false)

// 根据路由判断登录模式
const loginMode = computed(() => {
  if (route.path === '/admin-login') return 'admin'
  if (route.path === '/user-login') return 'user'
  return 'admin' // 默认管理员登录
})

const loginForm = reactive({
  username: '',
  password: ''
})

const registerForm = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  phone: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== registerForm.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const registerRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少 6 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

const handleLogin = async () => {
  if (!loginFormRef.value) return
  await loginFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const res = await userStore.login(loginForm)
        if (res.code === 20000) {
          ElMessage.success('登录成功')
          await userStore.getUserInfo()
          // 根据用户角色跳转到不同页面
          const userInfo = userStore.userInfo
          if (userInfo.roles && userInfo.roles.includes('admin')) {
            router.push('/dashboard')
          } else {
            router.push('/home')
          }
        } else {
          ElMessage.error(res.message || '登录失败')
        }
      } catch (error) {
        console.error(error)
      } finally {
        loading.value = false
      }
    }
  })
}

const showRegisterDialog = () => {
  registerDialogVisible.value = true
}

const handleRegister = async () => {
  if (!registerFormRef.value) return
  await registerFormRef.value.validate(async (valid) => {
    if (valid) {
      registerLoading.value = true
      try {
        const res = await register(registerForm)
        if (res.code === 20000) {
          ElMessage.success('注册成功，请登录')
          registerDialogVisible.value = false
          // 自动填充登录表单
          loginForm.username = registerForm.username
          loginForm.password = registerForm.password
        } else {
          ElMessage.error(res.message || '注册失败')
        }
      } catch (error) {
        console.error(error)
        ElMessage.error('注册失败')
      } finally {
        registerLoading.value = false
      }
    }
  })
}

onMounted(() => {
  // 如果是用户登录模式，可以添加一些初始化逻辑
  if (loginMode.value === 'user') {
    console.log('用户登录模式')
  }
})
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background-color: #f0f2f5;
}

.login-container.user {
  background: linear-gradient(135deg, #ff6b00 0%, #ff8c42 100%);
}

.login-card {
  width: 400px;
}

.card-header {
  text-align: center;
}

.card-header h2 {
  margin: 10px 0;
  color: #303133;
}

.logo-text {
  font-size: 24px;
  font-weight: bold;
  color: #ff6b00;
  margin-bottom: 10px;
  letter-spacing: 1px;
}

.subtitle {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

.register-tip {
  text-align: center;
  font-size: 14px;
  color: #606266;
}

.register-tip span {
  margin-right: 5px;
}

/* 响应式适配 */
@media (max-width: 768px) {
  .login-card {
    width: 90%;
    max-width: 400px;
  }
}
</style>
