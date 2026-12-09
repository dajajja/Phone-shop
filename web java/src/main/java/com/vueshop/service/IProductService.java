package com.vueshop.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vueshop.dto.ProductAddRequest;
import com.vueshop.dto.ProductDTO;
import com.vueshop.dto.ProductQuery;
import com.vueshop.dto.ProductUpdateRequest;
import com.vueshop.entity.Product;

public interface IProductService extends IService<Product> {

    /**
     * 添加商品
     */
    ProductDTO addProduct(ProductAddRequest request);

    /**
     * 分页查询商品列表
     */
    Page<ProductDTO> getProductList(Page<Product> page, ProductQuery query);

    /**
     * 根据ID获取商品详情
     */
    ProductDTO getProductById(Long productId);

    /**
     * 删除商品
     */
    boolean deleteProduct(Long productId);

    /**
     * 更新商品
     */
    ProductDTO updateProduct(ProductUpdateRequest request);

    /**
     * 更新商品库存
     */
    boolean updateStock(Long productId, Integer changeAmount);
}
