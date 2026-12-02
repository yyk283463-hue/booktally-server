package com.booktally.mapper;

import com.booktally.entity.Product;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ProductMapper {

    int insert(Product product);

    int update(Product product);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    int increaseStock(@Param("id") Long id, @Param("quantity") int quantity);

    Product selectById(@Param("id") Long id);

    Product selectByIsbn(@Param("isbn") String isbn);

    long countByCondition(@Param("keyword") String keyword);

    List<Product> selectPage(@Param("keyword") String keyword,
                             @Param("offset") long offset,
                             @Param("limit") int limit);

    List<Product> selectEnabled();
}
