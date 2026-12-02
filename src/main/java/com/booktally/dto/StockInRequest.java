package com.booktally.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class StockInRequest {

    @NotNull(message = "供应商不能为空")
    private Long supplierId;

    @NotEmpty(message = "入库明细不能为空")
    @Valid
    private List<StockInItem> items;

    @Size(max = 255, message = "备注不能超过 255 个字符")
    private String remark;
}
