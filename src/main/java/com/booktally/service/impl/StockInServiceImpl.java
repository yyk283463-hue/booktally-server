package com.booktally.service.impl;

import com.booktally.common.BizException;
import com.booktally.common.UserContext;
import com.booktally.dto.StockInItem;
import com.booktally.dto.StockInRequest;
import com.booktally.entity.StockMovement;
import com.booktally.entity.Supplier;
import com.booktally.mapper.ProductMapper;
import com.booktally.mapper.StockMovementMapper;
import com.booktally.mapper.SupplierMapper;
import com.booktally.service.StockInService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class StockInServiceImpl implements StockInService {

    private static final String TYPE_IN = "IN";
    private static final DateTimeFormatter BIZ_NO_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");
    private static final AtomicInteger SEQ = new AtomicInteger(0);

    private final StockMovementMapper stockMovementMapper;
    private final ProductMapper productMapper;
    private final SupplierMapper supplierMapper;

    public StockInServiceImpl(StockMovementMapper stockMovementMapper,
                              ProductMapper productMapper,
                              SupplierMapper supplierMapper) {
        this.stockMovementMapper = stockMovementMapper;
        this.productMapper = productMapper;
        this.supplierMapper = supplierMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String stockIn(StockInRequest request) {
        Supplier supplier = supplierMapper.selectById(request.getSupplierId());
        if (supplier == null || supplier.getStatus() == 0) {
            throw new BizException("供应商不存在或已停用");
        }

        // 同一张单不能出现两次同一商品，否则唯一索引 uk_biz_product 会拦
        Set<Long> productIds = new HashSet<>();
        for (StockInItem item : request.getItems()) {
            if (!productIds.add(item.getProductId())) {
                throw new BizException("同一入库单不能重复录入商品，ID=" + item.getProductId());
            }
        }

        // 先全部校验再写入，避免循环写到一半才发现商品不存在
        for (StockInItem item : request.getItems()) {
            if (productMapper.selectById(item.getProductId()) == null) {
                throw new BizException("商品不存在，ID=" + item.getProductId());
            }
        }

        String bizNo = generateBizNo();
        Long operatorId = UserContext.getUserId();

        for (StockInItem item : request.getItems()) {
            StockMovement movement = new StockMovement();
            movement.setBizNo(bizNo);
            movement.setProductId(item.getProductId());
            movement.setType(TYPE_IN);
            movement.setQuantity(item.getQuantity());
            movement.setUnitPrice(item.getUnitPrice());
            // 入库时的成本就是本次进价
            movement.setUnitCost(item.getUnitPrice());
            movement.setAmount(item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
            movement.setSupplierId(request.getSupplierId());
            movement.setOperatorId(operatorId);
            movement.setRemark(request.getRemark());
            stockMovementMapper.insert(movement);

            int rows = productMapper.increaseStock(item.getProductId(), item.getQuantity());
            if (rows == 0) {
                throw new BizException("商品不存在，ID=" + item.getProductId());
            }
        }

        return bizNo;
    }

    @Override
    public List<StockMovement> getByBizNo(String bizNo) {
        List<StockMovement> movements = stockMovementMapper.selectByBizNo(bizNo);
        if (movements.isEmpty()) {
            throw new BizException(404, "单据不存在");
        }
        return movements;
    }

    /**
     * 单机可用的单号：毫秒时间戳 + 进程内自增序号。
     * 多实例部署会各自从 0 开始，需要换成 Redis INCR 或数据库号段，M7 再处理。
     */
    private String generateBizNo() {
        int seq = Math.floorMod(SEQ.incrementAndGet(), 1000);
        return "RK" + LocalDateTime.now().format(BIZ_NO_FORMAT) + String.format("%03d", seq);
    }
}
