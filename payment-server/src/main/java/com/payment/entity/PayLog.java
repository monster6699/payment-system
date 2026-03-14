package com.payment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("pay_log")
public class PayLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String type;
    private String orderNo;
    private String request;
    private String response;
    private LocalDateTime createdAt;

    public static final String TYPE_CREATE_ORDER    = "CREATE_ORDER";
    public static final String TYPE_CREATE_PAY      = "CREATE_PAY";
    public static final String TYPE_WECHAT_CALLBACK = "WECHAT_CALLBACK";
    public static final String TYPE_QUERY_ORDER     = "QUERY_ORDER";
    public static final String TYPE_CLOSE_ORDER     = "CLOSE_ORDER";
}
