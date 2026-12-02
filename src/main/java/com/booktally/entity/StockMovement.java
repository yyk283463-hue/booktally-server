package com.booktally.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class StockMovement {

    private Long id;
    private String bizNo;
    private Long productId;
    private String type;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal unitCost;
    private BigDecimal amount;
    private Long supplierId;
    private Long operatorId;
    private String remark;
    private LocalDateTime createTime;
}
