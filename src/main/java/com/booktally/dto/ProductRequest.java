package com.booktally.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 商品入参：刻意没有 stock 字段，库存只能通过入库/出库流水变动。
 */
@Data
public class ProductRequest {

    @Size(max = 20, message = "ISBN 不能超过 20 个字符")
    private String isbn;

    @NotBlank(message = "书名不能为空")
    @Size(max = 128, message = "书名不能超过 128 个字符")
    private String title;

    @Size(max = 64, message = "作者不能超过 64 个字符")
    private String author;

    @NotNull(message = "进价不能为空")
    @DecimalMin(value = "0", message = "进价不能为负数")
    private BigDecimal costPrice;

    @NotNull(message = "售价不能为空")
    @DecimalMin(value = "0", message = "售价不能为负数")
    private BigDecimal salePrice;

    @Min(value = 0, message = "预警阈值不能为负数")
    private Integer warnStock;
}
