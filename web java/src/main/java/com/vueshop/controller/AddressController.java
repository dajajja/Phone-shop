package com.vueshop.controller;

import com.vueshop.common.Result;
import com.vueshop.dto.AddressDTO;
import com.vueshop.entity.Address;
import com.vueshop.security.SecurityUtils;
import com.vueshop.service.AddressService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/address")
public class AddressController {

    private final AddressService addressService;

    public AddressController(AddressService addressService) {
        this.addressService = addressService;
    }

    @GetMapping
    public Result<List<Address>> list() {
        return Result.success(addressService.listByUser(SecurityUtils.currentUserId()));
    }

    @PostMapping
    public Result<Address> add(@Valid @RequestBody AddressDTO dto) {
        return Result.success(addressService.add(SecurityUtils.currentUserId(), dto));
    }

    @PutMapping("/{id}")
    public Result<Address> update(@PathVariable Long id, @Valid @RequestBody AddressDTO dto) {
        return Result.success(addressService.update(SecurityUtils.currentUserId(), id, dto));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        addressService.remove(SecurityUtils.currentUserId(), id);
        return Result.success();
    }

    @PutMapping("/{id}/default")
    public Result<Address> setDefault(@PathVariable Long id) {
        return Result.success(addressService.setDefault(SecurityUtils.currentUserId(), id));
    }
}
