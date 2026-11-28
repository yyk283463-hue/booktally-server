CREATE TABLE supplier (
                        id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
                        name        VARCHAR(64)  NOT NULL COMMENT '供应商名称',
                        contact     VARCHAR(32)  DEFAULT NULL COMMENT '联系人',
                        phone       VARCHAR(20)  DEFAULT NULL COMMENT '电话',
                        address     VARCHAR(128) DEFAULT NULL COMMENT '地址',
                        status      TINYINT      NOT NULL DEFAULT 1 COMMENT '1 启用，0 停用',
                        create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                        PRIMARY KEY (id),
                        UNIQUE KEY uk_name (name)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '供应商';
