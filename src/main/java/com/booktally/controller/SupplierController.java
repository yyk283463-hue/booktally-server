package com.booktally.controller;

import com.booktally.annotation.RequireAdmin;
import com.booktally.common.PageResult;
import com.booktally.common.Result;
import com.booktally.dto.SupplierRequest;
import com.booktally.entity.Supplier;
import com.booktally.service.SupplierService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/supplier")
public class SupplierController {

    private final SupplierService supplierService;

    public SupplierController(SupplierService supplierService) {
        this.supplierService = supplierService;
    }

    @RequireAdmin
    @PostMapping
    public Result<Void> create(@Valid @RequestBody SupplierRequest request) {
        supplierService.create(request);
        return Result.success();
    }

    @RequireAdmin
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody SupplierRequest request) {
        supplierService.update(id, request);
        return Result.success();
    }

    @RequireAdmin
    @PutMapping("/{id}/status")
    public Result<Void> changeStatus(@PathVariable Long id, @RequestParam Integer status) {
        supplierService.changeStatus(id, status);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<Supplier> getById(@PathVariable Long id) {
        return Result.success(supplierService.getById(id));
    }

    @GetMapping("/page")
    public Result<PageResult<Supplier>> page(@RequestParam(required = false) String name,
                                             @RequestParam(defaultValue = "1") int pageNum,
                                             @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(supplierService.page(name, pageNum, pageSize));
    }

    @GetMapping("/list")
    public Result<List<Supplier>> listEnabled() {
        return Result.success(supplierService.listEnabled());
    }
}
