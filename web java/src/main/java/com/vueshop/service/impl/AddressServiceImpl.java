package com.vueshop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vueshop.common.BusinessException;
import com.vueshop.dto.AddressDTO;
import com.vueshop.entity.Address;
import com.vueshop.mapper.AddressMapper;
import com.vueshop.service.AddressService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AddressServiceImpl extends ServiceImpl<AddressMapper, Address> implements AddressService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Address add(Long userId, AddressDTO dto) {
        Address address = new Address();
        address.setUserId(userId);
        address.setRecipientName(dto.getRecipientName());
        address.setPhone(dto.getPhone());
        address.setDetailAddress(dto.getDetailAddress());
        address.setCreateTime(LocalDateTime.now());

        boolean makeDefault = dto.getIsDefault() != null && dto.getIsDefault() == 1;
        if (makeDefault) {
            clearDefault(userId);
            address.setIsDefault(1);
        } else {
            long count = count(new LambdaQueryWrapper<Address>().eq(Address::getUserId, userId));
            address.setIsDefault(count == 0 ? 1 : 0);
        }
        save(address);
        return address;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Address update(Long userId, Long addressId, AddressDTO dto) {
        Address address = getOwned(userId, addressId);
        address.setRecipientName(dto.getRecipientName());
        address.setPhone(dto.getPhone());
        address.setDetailAddress(dto.getDetailAddress());

        if (dto.getIsDefault() != null && dto.getIsDefault() == 1) {
            clearDefault(userId);
            address.setIsDefault(1);
        } else if (dto.getIsDefault() != null && dto.getIsDefault() == 0) {
            address.setIsDefault(0);
        }
        updateById(address);
        return address;
    }

    @Override
    public void remove(Long userId, Long addressId) {
        getOwned(userId, addressId);
        removeById(addressId);
    }

    @Override
    public List<Address> listByUser(Long userId) {
        return list(new LambdaQueryWrapper<Address>()
                .eq(Address::getUserId, userId)
                .orderByDesc(Address::getIsDefault)
                .orderByDesc(Address::getCreateTime));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Address setDefault(Long userId, Long addressId) {
        Address address = getOwned(userId, addressId);
        clearDefault(userId);
        address.setIsDefault(1);
        updateById(address);
        return address;
    }

    private Address getOwned(Long userId, Long addressId) {
        Address address = getById(addressId);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new BusinessException("收货地址不存在");
        }
        return address;
    }

    private void clearDefault(Long userId) {
        update(null, new LambdaUpdateWrapper<Address>()
                .eq(Address::getUserId, userId)
                .set(Address::getIsDefault, 0));
    }
}
