package com.booktally.mapper;

import com.booktally.entity.StockMovement;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface StockMovementMapper {

    int insert(StockMovement movement);

    List<StockMovement> selectByBizNo(@Param("bizNo") String bizNo);
}
