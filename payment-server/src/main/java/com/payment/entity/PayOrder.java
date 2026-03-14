package com.payment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("pay_order")
public class PayOrder {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNo;
    private String title;
    private BigDecimal amount;
    private String status;
    private Long userId;
    private LocalDateTime createdAt;
    private LocalDateTime paidAt;

    public static final String STATUS_CREATED   = "CREATED";
    public static final String STATUS_PAYING    = "PAYING";
    public static final String STATUS_PAID      = "PAID";
    public static final String STATUS_CANCELLED = "CANCELLED";
    public static final String STATUS_REFUNDED  = "REFUNDED";
}
