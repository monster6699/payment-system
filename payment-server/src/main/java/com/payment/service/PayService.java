package com.payment.service;

import com.payment.dto.CreatePayRequest;
import com.payment.entity.PayTransaction;

import java.util.Map;

public interface PayService {
    PayTransaction createPay(CreatePayRequest request);

    PayTransaction getPayStatus(String orderNo);

    void handleWechatCallback(Map<String, String> callbackData);

    String mockCallback(String orderNo);
}
