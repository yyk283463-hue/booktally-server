package com.booktally.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class SupplierRequest {

    @NotBlank(message = "供应商名称不能为空")
    @Size(max = 64, message = "供应商名称不能超过 64 个字符")
    private String name;

    @Size(max = 32, message = "联系人不能超过 32 个字符")
    private String contact;

    @Size(max = 20, message = "电话不能超过 20 个字符")
    private String phone;

    @Size(max = 128, message = "地址不能超过 128 个字符")
    private String address;
}
