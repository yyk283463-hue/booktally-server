CREATE TABLE stock_movement (
                              id          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
                              biz_no      VARCHAR(32)   NOT NULL COMMENT '业务单号',
                              product_id  BIGINT        NOT NULL COMMENT '商品ID',
                              type        VARCHAR(16)   NOT NULL COMMENT 'IN 入库 / OUT 出库 / RETURN 退货 / ADJUST 调整',
                              quantity    INT           NOT NULL COMMENT '数量，正数，方向由 type 决定',
                              unit_price  DECIMAL(10,2) NOT NULL COMMENT '成交单价',
                              unit_cost   DECIMAL(10,2) DEFAULT NULL COMMENT '成本单价快照',
                              amount      DECIMAL(12,2) NOT NULL COMMENT '金额 = 数量 * 单价',
                              supplier_id BIGINT        DEFAULT NULL COMMENT '供应商ID，出库时为空',
                              operator_id BIGINT        NOT NULL COMMENT '操作人',
                              remark      VARCHAR(255)  DEFAULT NULL COMMENT '备注',
                              create_time DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
                              PRIMARY KEY (id),
                              UNIQUE KEY uk_biz_product (biz_no, product_id),
                              KEY idx_product_time (product_id, create_time),
                              KEY idx_type_time (type, create_time)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '库存流水';
