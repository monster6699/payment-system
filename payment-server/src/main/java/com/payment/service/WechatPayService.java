package com.payment.service;

import java.math.BigDecimal;
import java.util.Map;

public interface WechatPayService {
    String createNativeOrder(String orderNo, String title, BigDecimal amount);

    boolean verifyCallback(String serialNo, String nonce, String timestamp, String signature, String body);

    /**
     * 主动查询微信支付订单状态
     * @return trade_state: SUCCESS / NOTPAY / CLOSED / USERPAYING / REFUND 等，null 表示查询失败
     */
    Map<String, String> queryOrderStatus(String orderNo);
}
