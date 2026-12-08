import axios from 'axios'
export const categoryApi = {
  // 获取分类树
  getCategoryTree() {
    return axios.get('/category/tree')
  },
  // 获取一级分类
  getTopCategories() {
    return axios.get('/category/top')
  },
  // 根据父ID获取分类
  getCategoriesByParentId(parentId) {
    return axios.get(`/category/parent/${parentId}`)
  },
}
