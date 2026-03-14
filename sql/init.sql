CREATE DATABASE IF NOT EXISTS payment DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE payment;

CREATE TABLE IF NOT EXISTS pay_order (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_no    VARCHAR(64)    NOT NULL COMMENT '订单号',
    title       VARCHAR(256)   NOT NULL COMMENT '商品标题',
    amount      DECIMAL(10,2)  NOT NULL COMMENT '金额(元)',
    status      VARCHAR(32)    NOT NULL DEFAULT 'CREATED' COMMENT '状态: CREATED/PAYING/PAID/CANCELLED/REFUNDED',
    user_id     BIGINT         NOT NULL DEFAULT 0 COMMENT '用户ID',
    created_at  DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    paid_at     DATETIME       NULL,
    UNIQUE KEY uk_order_no (order_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS pay_transaction (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_no        VARCHAR(64)    NOT NULL COMMENT '订单号',
    pay_type        VARCHAR(32)    NOT NULL DEFAULT 'WECHAT_NATIVE' COMMENT '支付类型',
    transaction_id  VARCHAR(64)    NULL COMMENT '微信交易号',
    status          VARCHAR(32)    NOT NULL DEFAULT 'PENDING' COMMENT '状态: PENDING/SUCCESS/FAILED/CLOSED',
    amount          DECIMAL(10,2)  NOT NULL COMMENT '金额(元)',
    code_url        VARCHAR(512)   NULL COMMENT '二维码链接',
    created_at      DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_order_no (order_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS pay_log (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    type        VARCHAR(64)    NOT NULL COMMENT '日志类型',
    order_no    VARCHAR(64)    NULL COMMENT '关联订单号',
    request     TEXT           NULL COMMENT '请求内容',
    response    TEXT           NULL COMMENT '响应内容',
    created_at  DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_type (type),
    INDEX idx_order_no (order_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
