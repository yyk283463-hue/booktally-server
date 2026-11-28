package com.booktally.service;

import com.booktally.common.PageResult;
import com.booktally.dto.SupplierRequest;
import com.booktally.entity.Supplier;

import java.util.List;

public interface SupplierService {

    void create(SupplierRequest request);

    void update(Long id, SupplierRequest request);

    void changeStatus(Long id, Integer status);

    Supplier getById(Long id);

    PageResult<Supplier> page(String name, int pageNum, int pageSize);

    List<Supplier> listEnabled();
}
