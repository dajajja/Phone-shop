package com.vueshop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vueshop.dto.CartDTO;
import com.vueshop.dto.CartRequest;
import com.vueshop.entity.Cart;

import java.math.BigDecimal;
import java.util.List;

public interface ICartService extends IService<Cart> {

    /** 添加商品到购物车 **/
    CartDTO addToCart(Long userId, CartRequest request);

    /** 获取用户购物车列表 **/
    List<CartDTO> getCartList(Long userId);

    /** 更新购物车商品数量 **/
    CartDTO updateQuantity(Long userId, Long cartItemId, Integer quantity);

    /** 删除购物车商品 **/
    boolean removeFromCart(Long userId, Long cartItemId);

    /** 清空购物车 **/
    boolean clearCart(Long userId);

    /** 选中/取消选中商品 **/
    CartDTO toggleSelect(Long userId, Long cartItemId, Boolean isSelected);

    /** 获取购物车商品数量 **/
    Long getCartCount(Long userId);

    /** 获取选中商品的总金额 **/
    BigDecimal getSelectedTotal(Long userId);
}
