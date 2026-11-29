package com.booktally.service.impl;

import com.booktally.common.BizException;
import com.booktally.common.PageResult;
import com.booktally.dto.ProductRequest;
import com.booktally.entity.Product;
import com.booktally.mapper.ProductMapper;
import com.booktally.service.ProductService;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {

    private static final int DEFAULT_WARN_STOCK = 5;

    private final ProductMapper productMapper;

    public ProductServiceImpl(ProductMapper productMapper) {
        this.productMapper = productMapper;
    }

    @Override
    public void create(ProductRequest request) {
        String isbn = normalizeIsbn(request.getIsbn());
        if (isbn != null && productMapper.selectByIsbn(isbn) != null) {
            throw new BizException("ISBN 已存在");
        }

        Product product = new Product();
        product.setIsbn(isbn);
        product.setTitle(request.getTitle());
        product.setAuthor(request.getAuthor());
        product.setCostPrice(request.getCostPrice());
        product.setSalePrice(request.getSalePrice());
        product.setWarnStock(request.getWarnStock() == null ? DEFAULT_WARN_STOCK : request.getWarnStock());

        try {
            productMapper.insert(product);
        } catch (DuplicateKeyException e) {
            throw new BizException("ISBN 已存在");
        }
    }

    @Override
    public void update(Long id, ProductRequest request) {
        if (productMapper.selectById(id) == null) {
            throw new BizException(404, "商品不存在");
        }

        String isbn = normalizeIsbn(request.getIsbn());
        if (isbn != null) {
            Product sameIsbn = productMapper.selectByIsbn(isbn);
            if (sameIsbn != null && !sameIsbn.getId().equals(id)) {
                throw new BizException("ISBN 已存在");
            }
        }

        Product product = new Product();
        product.setId(id);
        product.setIsbn(isbn);
        product.setTitle(request.getTitle());
        product.setAuthor(request.getAuthor());
        product.setCostPrice(request.getCostPrice());
        product.setSalePrice(request.getSalePrice());
        product.setWarnStock(request.getWarnStock() == null ? DEFAULT_WARN_STOCK : request.getWarnStock());

        try {
            productMapper.update(product);
        } catch (DuplicateKeyException e) {
            throw new BizException("ISBN 已存在");
        }
    }

    @Override
    public void changeStatus(Long id, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new BizException("状态值只能是 0 或 1");
        }
        if (productMapper.selectById(id) == null) {
            throw new BizException(404, "商品不存在");
        }
        productMapper.updateStatus(id, status);
    }

    @Override
    public Product getById(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BizException(404, "商品不存在");
        }
        return product;
    }

    @Override
    public PageResult<Product> page(String keyword, int pageNum, int pageSize) {
        pageNum = Math.max(pageNum, 1);
        pageSize = Math.min(Math.max(pageSize, 1), 100);

        long total = productMapper.countByCondition(keyword);
        long offset = (long) (pageNum - 1) * pageSize;
        List<Product> rows = productMapper.selectPage(keyword, offset, pageSize);

        return new PageResult<>(total, pageNum, pageSize, rows);
    }

    @Override
    public List<Product> listEnabled() {
        return productMapper.selectEnabled();
    }

    /**
     * 空字符串必须转成 null：唯一索引下两个空字符串会互相冲突，
     * 而 NULL 可以重复，正好对应“没有 ISBN 的旧书”。
     */
    private String normalizeIsbn(String isbn) {
        if (isbn == null) {
            return null;
        }
        String trimmed = isbn.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
