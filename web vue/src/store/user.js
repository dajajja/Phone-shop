import { defineStore } from 'pinia'
import { ref } from 'vue'
import axios from 'axios'
import { cartApi } from '@/api/cart'

export const useUserStore = defineStore('user', () => {
  const username = ref('')
  const token = ref('')
  const isAuthenticated = ref(false)
  const userInfo = ref({}) // 新增用户信息对象
  const cartCount = ref(0) // 购物车商品数量

  // 登录成功后设置用户信息和token
  function setUser(userData) {
    username.value = userData.username
    token.value = userData.token
    isAuthenticated.value = true
    // 存储token到localStorage
    localStorage.setItem('token', userData.token)
    // 登录后立即获取购物车数量
    fetchCartCount()
  }

  // 新增：设置用户信息
  function setUserInfo(info) {
    userInfo.value = info
  }

  // 新增：获取用户信息
  async function fetchUserInfo() {
    try {
      const response = await axios.get('/user/info')
      if (response.data.code === 200) {
        setUserInfo(response.data.data)
      }
      return response.data.data
    } catch (error) {
      console.error('获取用户信息失败', error)
      throw error
    }
  }

  // 获取购物车数量
  async function fetchCartCount() {
    try {
      if (!isAuthenticated.value) {
        cartCount.value = 0
        return 0
      }
      const response = await cartApi.getCartCount()
      if (response.code === 200) {
        cartCount.value = response.data
        return response.data
      }
    } catch (error) {
      console.error('获取购物车数量失败', error)
      cartCount.value = 0
      return 0
    }
  }

  // 更新购物车数量（手动增减）
  function updateCartCount(change) {
    cartCount.value += change
    if (cartCount.value < 0) cartCount.value = 0
  }

  // 设置购物车数量
  function setCartCount(count) {
    cartCount.value = count
  }

  // 注销 - 增加调用后端退出接口
  async function logout() {
    try {
      // 调用后端退出接口
      await axios.post('/user/logout')
    } catch (error) {
      console.error('退出请求错误', error)
      // 即使退出接口调用失败，也继续执行前端退出逻辑
    } finally {
      // 执行前端退出逻辑
      username.value = ''
      token.value = ''
      isAuthenticated.value = false
      userInfo.value = {}
      cartCount.value = 0
      localStorage.removeItem('token')
    }
  }

  function init() {
    const savedToken = localStorage.getItem('token')
    if (savedToken) {
      token.value = savedToken
      isAuthenticated.value = true
      // 注意：这里没有用户名，如果需要，可以单独存储用户名或通过API获取用户信息
      fetchUserInfo().catch(err => console.error('初始化获取用户信息失败', err))
      fetchCartCount().catch(err => console.error('初始化获取购物车数量失败', err))
    }
  }

  // 初始化调用
  init()

  return {
    username,
    token,
    isAuthenticated,
    userInfo, // 导出userInfo
    cartCount,
    setUser,
    setUserInfo,
    fetchUserInfo,
    fetchCartCount,
    updateCartCount,
    setCartCount,
    logout,
    init
  }
})
