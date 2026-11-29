package com.booktally.service;

import com.booktally.common.PageResult;
import com.booktally.dto.ProductRequest;
import com.booktally.entity.Product;

import java.util.List;

public interface ProductService {

    void create(ProductRequest request);

    void update(Long id, ProductRequest request);

    void changeStatus(Long id, Integer status);

    Product getById(Long id);

    PageResult<Product> page(String keyword, int pageNum, int pageSize);

    List<Product> listEnabled();
}
