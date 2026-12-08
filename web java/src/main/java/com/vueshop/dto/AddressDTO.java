package com.vueshop.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * 收货地址请求参数
 */
@Data
public class AddressDTO {

    @NotBlank(message = "收货人姓名不能为空")
    private String recipientName;

    @NotBlank(message = "联系电话不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    @NotBlank(message = "详细地址不能为空")
    private String detailAddress;

    @Min(value = 0, message = "是否默认只能是0或1")
    @Max(value = 1, message = "是否默认只能是0或1")
    private Integer isDefault;
}
