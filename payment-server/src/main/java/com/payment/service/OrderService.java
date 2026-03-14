package com.payment.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.payment.dto.CreateOrderRequest;
import com.payment.entity.PayOrder;

public interface OrderService {
    PayOrder createOrder(CreateOrderRequest request);

    PayOrder getByOrderNo(String orderNo);

    Page<PayOrder> listOrders(int page, int size, String status);

    void updateStatus(String orderNo, String status);

    void cancelOrder(String orderNo);
}
