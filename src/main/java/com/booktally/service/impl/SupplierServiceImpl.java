package com.booktally.service.impl;

import com.booktally.common.BizException;
import com.booktally.common.PageResult;
import com.booktally.dto.SupplierRequest;
import com.booktally.entity.Supplier;
import com.booktally.mapper.SupplierMapper;
import com.booktally.service.SupplierService;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SupplierServiceImpl implements SupplierService {

    private final SupplierMapper supplierMapper;

    public SupplierServiceImpl(SupplierMapper supplierMapper) {
        this.supplierMapper = supplierMapper;
    }

    @Override
    public void create(SupplierRequest request) {
        if (supplierMapper.selectByName(request.getName()) != null) {
            throw new BizException("供应商名称已存在");
        }

        Supplier supplier = new Supplier();
        supplier.setName(request.getName());
        supplier.setContact(request.getContact());
        supplier.setPhone(request.getPhone());
        supplier.setAddress(request.getAddress());

        try {
            supplierMapper.insert(supplier);
        } catch (DuplicateKeyException e) {
            throw new BizException("供应商名称已存在");
        }
    }

    @Override
    public void update(Long id, SupplierRequest request) {
        if (supplierMapper.selectById(id) == null) {
            throw new BizException(404, "供应商不存在");
        }

        Supplier sameName = supplierMapper.selectByName(request.getName());
        if (sameName != null && !sameName.getId().equals(id)) {
            throw new BizException("供应商名称已存在");
        }

        Supplier supplier = new Supplier();
        supplier.setId(id);
        supplier.setName(request.getName());
        supplier.setContact(request.getContact());
        supplier.setPhone(request.getPhone());
        supplier.setAddress(request.getAddress());

        try {
            supplierMapper.update(supplier);
        } catch (DuplicateKeyException e) {
            throw new BizException("供应商名称已存在");
        }
    }

    @Override
    public void changeStatus(Long id, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new BizException("状态值只能是 0 或 1");
        }
        if (supplierMapper.selectById(id) == null) {
            throw new BizException(404, "供应商不存在");
        }
        supplierMapper.updateStatus(id, status);
    }

    @Override
    public Supplier getById(Long id) {
        Supplier supplier = supplierMapper.selectById(id);
        if (supplier == null) {
            throw new BizException(404, "供应商不存在");
        }
        return supplier;
    }

    @Override
    public PageResult<Supplier> page(String name, int pageNum, int pageSize) {
        pageNum = Math.max(pageNum, 1);
        pageSize = Math.min(Math.max(pageSize, 1), 100);

        long total = supplierMapper.countByCondition(name);
        long offset = (long) (pageNum - 1) * pageSize;
        List<Supplier> rows = supplierMapper.selectPage(name, offset, pageSize);

        return new PageResult<>(total, pageNum, pageSize, rows);
    }

    @Override
    public List<Supplier> listEnabled() {
        return supplierMapper.selectEnabled();
    }
}
