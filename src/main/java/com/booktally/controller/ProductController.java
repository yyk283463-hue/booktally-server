package com.booktally.controller;

import com.booktally.annotation.RequireAdmin;
import com.booktally.common.PageResult;
import com.booktally.common.Result;
import com.booktally.dto.ProductRequest;
import com.booktally.entity.Product;
import com.booktally.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/product")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @RequireAdmin
    @PostMapping
    public Result<Void> create(@Valid @RequestBody ProductRequest request) {
        productService.create(request);
        return Result.success();
    }

    @RequireAdmin
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        productService.update(id, request);
        return Result.success();
    }

    @RequireAdmin
    @PutMapping("/{id}/status")
    public Result<Void> changeStatus(@PathVariable Long id, @RequestParam Integer status) {
        productService.changeStatus(id, status);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<Product> getById(@PathVariable Long id) {
        return Result.success(productService.getById(id));
    }

    @GetMapping("/page")
    public Result<PageResult<Product>> page(@RequestParam(required = false) String keyword,
                                            @RequestParam(defaultValue = "1") int pageNum,
                                            @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(productService.page(keyword, pageNum, pageSize));
    }

    @GetMapping("/list")
    public Result<List<Product>> listEnabled() {
        return Result.success(productService.listEnabled());
    }
}
