package com.vueshop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vueshop.dto.AddressDTO;
import com.vueshop.entity.Address;

import java.util.List;

public interface AddressService extends IService<Address> {

    /** 新增地址 */
    Address add(Long userId, AddressDTO dto);

    /** 修改地址 */
    Address update(Long userId, Long addressId, AddressDTO dto);

    /** 删除地址 */
    void remove(Long userId, Long addressId);

    /** 查询用户地址列表 */
    List<Address> listByUser(Long userId);

    /** 设置默认地址 */
    Address setDefault(Long userId, Long addressId);
}
