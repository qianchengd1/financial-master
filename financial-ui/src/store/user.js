import { defineStore } from 'pinia'
import { login, getUserInfo, logout } from '../api/user'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userInfo: JSON.parse(localStorage.getItem('userInfo') || '{}')
  }),
  actions: {
    async login(loginForm) {
      const res = await login(loginForm)
      if (res.code === 20000) {
        this.token = res.data.token
        localStorage.setItem('token', this.token)
        return res
      }
      return res
    },
    async getUserInfo() {
      const res = await getUserInfo(this.token)
      if (res.code === 20000) {
        this.userInfo = res.data
        localStorage.setItem('userInfo', JSON.stringify(this.userInfo))
      }
      return res
    },
    async logout() {
      await logout(this.token)
      this.token = ''
      this.userInfo = {}
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
    }
  }
})
