CREATE TABLE product (
                       id          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
                       isbn        VARCHAR(20)   DEFAULT NULL COMMENT '书号，可空',
                       title       VARCHAR(128)  NOT NULL COMMENT '书名',
                       author      VARCHAR(64)   DEFAULT NULL COMMENT '作者',
                       cost_price  DECIMAL(10,2) NOT NULL COMMENT '进价',
                       sale_price  DECIMAL(10,2) NOT NULL COMMENT '售价',
                       stock       INT           NOT NULL DEFAULT 0 COMMENT '当前库存，只能由流水变动',
                       warn_stock  INT           NOT NULL DEFAULT 5 COMMENT '库存预警阈值',
                       status      TINYINT       NOT NULL DEFAULT 1 COMMENT '1 在售，0 停售',
                       create_time DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       update_time DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                       PRIMARY KEY (id),
                       UNIQUE KEY uk_isbn (isbn)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '商品';
