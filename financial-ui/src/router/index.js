import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../store/user'

const routes = [
  // 欢迎页 - 默认入口
  {
    path: '/',
    name: 'Welcome',
    component: () => import('../views/Welcome.vue')
  },
  // 用户登录
  {
    path: '/user-login',
    name: 'UserLogin',
    component: () => import('../views/Login.vue')
  },
  // 管理员登录
  {
    path: '/admin-login',
    name: 'AdminLogin',
    component: () => import('../views/Login.vue')
  },
  // 兼容旧的登录路由
  {
    path: '/login',
    redirect: '/admin-login'
  },
  // 乡村果园采摘记账系统路由
  // 管理端路由
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: () => import('../views/dashboard/Index.vue'),
    meta: { requiresAuth: true, role: 'admin' }
  },
  {
    path: '/orchard',
    name: 'Orchard',
    component: () => import('../views/orchard/Index.vue'),
    meta: { requiresAuth: true, role: 'admin' }
  },
  {
    path: '/fruit',
    name: 'Fruit',
    component: () => import('../views/fruit/Index.vue'),
    meta: { requiresAuth: true, role: 'admin' }
  },
  {
    path: '/schedule',
    name: 'Schedule',
    component: () => import('../views/schedule/Index.vue'),
    meta: { requiresAuth: true, role: 'admin' }
  },
  {
    path: '/order',
    name: 'Order',
    component: () => import('../views/order/Index.vue'),
    meta: { requiresAuth: true, role: 'admin' }
  },
  {
    path: '/activity',
    name: 'Activity',
    component: () => import('../views/activity/Index.vue'),
    meta: { requiresAuth: true, role: 'admin' }
  },
  {
    path: '/comment',
    name: 'Comment',
    component: () => import('../views/comment/Index.vue'),
    meta: { requiresAuth: true, role: 'admin' }
  },
  {
    path: '/coupon',
    name: 'Coupon',
    component: () => import('../views/coupon/Index.vue'),
    meta: { requiresAuth: true, role: 'admin' }
  },
  // 原有财务系统路由（保留）
  {
    path: '/user',
    name: 'User',
    component: () => import('../views/user/Index.vue'),
    meta: { requiresAuth: true, role: 'admin' }
  },
  // 用户端路由 - 支持游客浏览
  {
    path: '/home',
    name: 'Home',
    component: () => import('../views/client/Home.vue'),
    meta: { requiresAuth: false, allowGuest: true }
  },
  {
    path: '/booking',
    name: 'Booking',
    component: () => import('../views/client/Booking.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/my-orders',
    name: 'MyOrders',
    component: () => import('../views/client/MyOrders.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('../views/client/Profile.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/my-coupons',
    name: 'MyCoupons',
    component: () => import('../views/client/MyCoupons.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/fruit/:id',
    name: 'FruitDetail',
    component: () => import('../views/client/FruitDetail.vue'),
    meta: { requiresAuth: false, allowGuest: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  const token = userStore.token

  // 不需要登录的页面直接放行
  if (!to.meta.requiresAuth || to.meta.allowGuest) {
    next()
    return
  }

  // 需要登录但没有token，跳转到对应的登录页
  if (to.meta.requiresAuth && !token) {
    // 管理端路由跳转到管理员登录
    if (to.meta.role === 'admin') {
      next('/admin-login')
    } else {
      // 用户端路由跳转到用户登录
      next('/user-login')
    }
    return
  }

  next()
})

export default router
