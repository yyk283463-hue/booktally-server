CREATE TABLE sys_user (
                          id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
                          username    VARCHAR(32)  NOT NULL COMMENT '登录名',
                          password    VARCHAR(100) NOT NULL COMMENT 'BCrypt 密文',
                          role        VARCHAR(16)  NOT NULL DEFAULT 'CLERK' COMMENT 'ADMIN / CLERK',
                          status      TINYINT      NOT NULL DEFAULT 1 COMMENT '1 启用，0 禁用',
                          create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                          PRIMARY KEY (id),
                          UNIQUE KEY uk_username (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '系统用户';