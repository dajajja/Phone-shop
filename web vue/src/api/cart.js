import request from '@/utils/request'
export const cartApi = {
  // 添加商品到购物车
  addToCart: (data) => request.post('/cart/add', data),
  // 获取购物车列表
  getCartList: () => request.get('/cart/list'),
  // 更新商品数量
  updateQuantity: (cartItemId, quantity) => request.put('/cart/updateQuantity', null, {
    params: { cartItemId, quantity }
  }),
  // 删除购物车商品
  removeFromCart: (cartItemId) => request.delete(`/cart/remove/${cartItemId}`),
  // 清空购物车
  clearCart: () => request.delete('/cart/clear'),
  // 选中/取消选中商品
  toggleSelect: (cartItemId, isSelected) => request.put('/cart/toggleSelect', null, {
    params: { cartItemId, isSelected }
  }),
  // 获取购物车商品数量
  getCartCount: () => request.get('/cart/count'),
  // 获取选中商品总金额
  getSelectedTotal: () => request.get('/cart/total')
}
