package com.payment.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.payment.common.PageResult;
import com.payment.common.Result;
import com.payment.dto.CreateOrderRequest;
import com.payment.entity.PayOrder;
import com.payment.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/create")
    public Result<PayOrder> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        PayOrder order = orderService.createOrder(request);
        return Result.ok(order);
    }

    @GetMapping("/query")
    public Result<PayOrder> queryOrder(@RequestParam String orderNo) {
        PayOrder order = orderService.getByOrderNo(orderNo);
        return Result.ok(order);
    }

    @GetMapping("/list")
    public Result<PageResult<PayOrder>> listOrders(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status) {
        Page<PayOrder> pageResult = orderService.listOrders(page, size, status);
        return Result.ok(PageResult.of(pageResult.getRecords(), pageResult.getTotal(), page, size));
    }

    @PostMapping("/cancel")
    public Result<Void> cancelOrder(@RequestParam String orderNo) {
        orderService.cancelOrder(orderNo);
        return Result.ok();
    }
}
