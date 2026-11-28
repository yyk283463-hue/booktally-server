package com.booktally.mapper;

import com.booktally.entity.Supplier;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface SupplierMapper {

    int insert(Supplier supplier);

    int update(Supplier supplier);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    Supplier selectById(@Param("id") Long id);

    Supplier selectByName(@Param("name") String name);

    long countByCondition(@Param("name") String name);

    List<Supplier> selectPage(@Param("name") String name,
                              @Param("offset") long offset,
                              @Param("limit") int limit);

    List<Supplier> selectEnabled();
}
