import { defineStore } from 'pinia'
import { ref } from 'vue'
import { authApi } from '../api/index.js'

export const useAuthStore = defineStore('auth', () => {
  const token    = ref(localStorage.getItem('admin_token') || '')
  const adminInfo = ref(null)

  async function login(username, password) {
    const res = await authApi.login({ username, password })
    token.value = res.data.token
    adminInfo.value = res.data
    localStorage.setItem('admin_token', res.data.token)
  }

  async function logout() {
    await authApi.logout().catch(() => {})
    token.value = ''
    adminInfo.value = null
    localStorage.removeItem('admin_token')
  }

  async function fetchInfo() {
    if (!token.value) return
    try {
      const res = await authApi.info()
      adminInfo.value = res.data
    } catch {}
  }

  const isLoggedIn = () => !!token.value

  return { token, adminInfo, login, logout, fetchInfo, isLoggedIn }
})
