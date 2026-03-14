package com.payment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("pay_transaction")
public class PayTransaction {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNo;
    private String payType;
    private String transactionId;
    private String status;
    private BigDecimal amount;
    private String codeUrl;
    private LocalDateTime createdAt;

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_SUCCESS = "SUCCESS";
    public static final String STATUS_FAILED  = "FAILED";
    public static final String STATUS_CLOSED  = "CLOSED";
}
