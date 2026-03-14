package com.payment.controller;

import com.payment.common.Result;
import com.payment.dto.CreatePayRequest;
import com.payment.entity.PayTransaction;
import com.payment.service.PayService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pay")
@RequiredArgsConstructor
public class PayController {

    private final PayService payService;

    @PostMapping("/create")
    public Result<PayTransaction> createPay(@Valid @RequestBody CreatePayRequest request) {
        PayTransaction transaction = payService.createPay(request);
        return Result.ok(transaction);
    }

    @GetMapping("/status")
    public Result<PayTransaction> getPayStatus(@RequestParam String orderNo) {
        PayTransaction transaction = payService.getPayStatus(orderNo);
        return Result.ok(transaction);
    }

    @PostMapping("/mock-callback")
    public Result<String> mockCallback(@RequestParam String orderNo) {
        String msg = payService.mockCallback(orderNo);
        return Result.ok(msg);
    }
}
