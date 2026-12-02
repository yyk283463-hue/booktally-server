package com.booktally.controller;

import com.booktally.annotation.RequireAdmin;
import com.booktally.common.Result;
import com.booktally.dto.StockInRequest;
import com.booktally.entity.StockMovement;
import com.booktally.service.StockInService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/stock")
public class StockInController {

    private final StockInService stockInService;

    public StockInController(StockInService stockInService) {
        this.stockInService = stockInService;
    }

    @RequireAdmin
    @PostMapping("/in")
    public Result<String> stockIn(@Valid @RequestBody StockInRequest request) {
        return Result.success(stockInService.stockIn(request));
    }

    @GetMapping("/movement/{bizNo}")
    public Result<List<StockMovement>> getByBizNo(@PathVariable String bizNo) {
        return Result.success(stockInService.getByBizNo(bizNo));
    }
}
