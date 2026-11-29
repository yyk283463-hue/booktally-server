package com.booktally.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Product {

    private Long id;
    private String isbn;
    private String title;
    private String author;
    private BigDecimal costPrice;
    private BigDecimal salePrice;
    private Integer stock;
    private Integer warnStock;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
