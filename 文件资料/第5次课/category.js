import { defineStore } from 'pinia'
import { ref } from 'vue'
import { categoryApi } from '@/api/category'

export const useCategoryStore = defineStore('category', () => {
  const topCategories = ref([]) // 一级分类
  const categoryTree = ref([])  // 完整分类树
  const currentCategory = ref(null) // 当前选中的分类
  // 获取一级分类
  async function fetchTopCategories() {
    try {
      const response = await categoryApi.getTopCategories()
      if (response.data.code === 200) {
        topCategories.value = response.data.data
      }
      return topCategories.value
    } catch (error) {
      console.error('获取一级分类失败', error)
      throw error
    }
  }
  // 获取完整分类树
  async function fetchCategoryTree() {
    try {
      const response = await categoryApi.getCategoryTree()
      if (response.data.code === 200) {
        categoryTree.value = response.data.data
      }
      return categoryTree.value
    } catch (error) {
      console.error('获取分类树失败', error)
      throw error
    }
  }
  // 设置当前选中的分类
  function setCurrentCategory(category) {
    currentCategory.value = category
  }
  
  return {
    topCategories,
    categoryTree,
    currentCategory,
    fetchTopCategories,
    fetchCategoryTree,
    setCurrentCategory
  }
})