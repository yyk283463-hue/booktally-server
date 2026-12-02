package com.booktally.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class StockInItem {

    @NotNull(message = "商品ID不能为空")
    private Long productId;

    @NotNull(message = "入库数量不能为空")
    @Min(value = 1, message = "入库数量必须大于 0")
    private Integer quantity;

    @NotNull(message = "进价不能为空")
    @DecimalMin(value = "0", message = "进价不能为负数")
    private BigDecimal unitPrice;
}
