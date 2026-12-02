package com.booktally.service;

import com.booktally.dto.StockInRequest;
import com.booktally.entity.StockMovement;

import java.util.List;

public interface StockInService {

    String stockIn(StockInRequest request);

    List<StockMovement> getByBizNo(String bizNo);
}
