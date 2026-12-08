import { defineStore } from 'pinia'
import { ref } from 'vue'
export const useUserStore = defineStore('user', () => {
  const username = ref('')
  const token = ref('')
  const isAuthenticated = ref(false)
  // 登录成功后设置用户信息和token
  function setUser(userData) {
    username.value = userData.username
    token.value = userData.token
    isAuthenticated.value = true
  }
  // 注销
  function logout() {
    username.value = ''
    token.value = ''
    isAuthenticated.value = false
    localStorage.removeItem('token')
  }
  // 初始化时从localStorage恢复token
  function init() {
    const savedToken = localStorage.getItem('token')
    if (savedToken) {
      token.value = savedToken
      isAuthenticated.value = true
      // 注意：这里没有用户名，如果需要，可以单独存储用户名或通过API获取用户信息
    }
  }
  // 初始化调用
  init()
  return {
    username,
    token,
    isAuthenticated,
    setUser,
    logout,
    init
  }
})