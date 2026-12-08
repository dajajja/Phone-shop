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

  // 清空商品列表
  function clearProductList() {
    productList.value = []
  }

  return {
    currentProduct,
    productList,
    loading,
    fetchProductDetail,
    clearProductList
  }
})
