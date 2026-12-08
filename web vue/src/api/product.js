import axios from 'axios'
export const productApi = {
  getProductPage(params){
    return axios.get('/product/list',{params});
  },
  // 获取商品详情
  getProductDetail(productId) {
    return axios.get(`/product/detail/${productId}`)
  }
}
