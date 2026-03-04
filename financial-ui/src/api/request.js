import axios from 'axios'
import { ElMessage } from 'element-plus'

const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// 请求拦截器
request.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['X-Token'] = token
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器
request.interceptors.response.use(
response => {
const res = response.data
// 后端返回的成功状态码是20000
if (res.code !== 20000) {
  if (res.code === 401) {
    ElMessage.error(res.message || '登录失效，请重新登录')
    // 清除本地 token
    localStorage.removeItem('token')
    // 跳转到登录页 (根据当前路径决定跳转到哪个登录页，或者统一跳转)
    // 简单处理：刷新页面或跳转到默认登录页
    // 这里需要引入 router，但 request.js 是在 store 之前初始化的，直接引入可能会有问题
    // 可以使用 window.location.href 跳转
    const adminPaths = ['/dashboard', '/orchard', '/fruit', '/schedule', '/order', '/activity', '/comment', '/coupon', '/user'];
    const isAdminPath = adminPaths.some(path => window.location.pathname.startsWith(path));
    
    if (isAdminPath || window.location.pathname === '/admin-login') {
         window.location.href = '/admin-login'
    } else {
         window.location.href = '/user-login'
    }
  } else {
    ElMessage.error(res.message || '请求失败')
  }
  return Promise.reject(new Error(res.message || 'Error'))
}
return res
},
error => {
ElMessage.error(error.message || '网络错误')
return Promise.reject(error)
}
)

export default request
