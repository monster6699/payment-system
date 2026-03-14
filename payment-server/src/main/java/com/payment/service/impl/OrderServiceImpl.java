package com.payment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.payment.common.BusinessException;
import com.payment.dto.CreateOrderRequest;
import com.payment.entity.PayOrder;
import com.payment.mapper.PayOrderMapper;
import com.payment.service.OrderService;
import com.payment.service.PayLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final PayOrderMapper orderMapper;
    private final PayLogService payLogService;

    @Override
    @Transactional
    public PayOrder createOrder(CreateOrderRequest request) {
        PayOrder order = new PayOrder();
        order.setOrderNo(generateOrderNo());
        order.setTitle(request.getTitle());
        order.setAmount(request.getAmount());
        order.setStatus(PayOrder.STATUS_CREATED);
        order.setUserId(request.getUserId() != null ? request.getUserId() : 0L);
        order.setCreatedAt(LocalDateTime.now());

        orderMapper.insert(order);
        log.info("创建订单成功: {}", order.getOrderNo());

        payLogService.log("CREATE_ORDER", order.getOrderNo(),
                String.format("{\"title\":\"%s\",\"amount\":%s}", order.getTitle(), order.getAmount()),
                "{\"code\":200,\"msg\":\"success\"}");

        return order;
    }

    @Override
    public PayOrder getByOrderNo(String orderNo) {
        LambdaQueryWrapper<PayOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PayOrder::getOrderNo, orderNo);
        PayOrder order = orderMapper.selectOne(wrapper);
        if (order == null) {
            throw new BusinessException(404, "订单不存在: " + orderNo);
        }
        return order;
    }

    @Override
    public Page<PayOrder> listOrders(int page, int size, String status) {
        LambdaQueryWrapper<PayOrder> wrapper = new LambdaQueryWrapper<>();
        if (status != null && !status.isEmpty()) {
            wrapper.eq(PayOrder::getStatus, status);
        }
        wrapper.orderByDesc(PayOrder::getCreatedAt);
        return orderMapper.selectPage(new Page<>(page, size), wrapper);
    }

    @Override
    @Transactional
    public void updateStatus(String orderNo, String status) {
        LambdaUpdateWrapper<PayOrder> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(PayOrder::getOrderNo, orderNo)
                .set(PayOrder::getStatus, status);
        if (PayOrder.STATUS_PAID.equals(status)) {
            wrapper.set(PayOrder::getPaidAt, LocalDateTime.now());
        }
        int rows = orderMapper.update(null, wrapper);
        if (rows == 0) {
            throw new BusinessException("更新订单状态失败: " + orderNo);
        }
        log.info("更新订单状态: {} -> {}", orderNo, status);
    }

    @Override
    @Transactional
    public void cancelOrder(String orderNo) {
        PayOrder order = getByOrderNo(orderNo);
        if (!PayOrder.STATUS_CREATED.equals(order.getStatus())) {
            throw new BusinessException("只能取消待支付的订单");
        }
        updateStatus(orderNo, PayOrder.STATUS_CANCELLED);
    }

    private String generateOrderNo() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        int random = ThreadLocalRandom.current().nextInt(1000, 9999);
        return "ORD" + dateStr + random;
    }
}
