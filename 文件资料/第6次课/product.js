import { defineStore } from 'pinia'
import { ref } from 'vue'
import { productApi } from '@/api/product'

export const useProductStore = defineStore('product', () => {
  const currentProduct = ref(null) // 当前商品详情
  const productList = ref([])      // 商品列表
  const loading = ref(false)       // 加载状态
   
  // 获取商品详情
  async function fetchProductDetail(productId) {
    loading.value = true
    try {
      const response = await productApi.getProductDetail(productId)
      if (response.data.code === 200) {
        currentProduct.value = response.data.data
      }
      return currentProduct.value
    } catch (error) {
      console.error('获取商品详情失败', error)
      throw error
    } finally {
      loading.value = false
    }
  }
  
  // 根据分类ID获取商品列表
  async function fetchProductsByCategoryId(categoryId) {
    loading.value = true
    try {
      const response = await productApi.getProductsByCategoryId(categoryId)
      if (response.data.code === 200) {
        productList.value = response.data.data
      }
      return productList.value
    } catch (error) {
      console.error('获取商品列表失败', error)
      throw error
    } finally {
      loading.value = false
    }
  }
  
  // 搜索商品
  async function searchProducts(keyword) {
    loading.value = true
    try {
      const response = await productApi.searchProducts(keyword)
      if (response.data.code === 200) {
        productList.value = response.data.data
      }
      return productList.value
    } catch (error) {
      console.error('搜索商品失败', error)
      throw error
    } finally {
      loading.value = false
    }
  }
  
  // 清空商品列表
  function clearProductList() {
    productList.value = []
  }
  
  return {
    currentProduct,
    productList,
    loading,
    fetchProductDetail,
    fetchProductsByCategoryId,
    searchProducts,
    clearProductList
  }
})