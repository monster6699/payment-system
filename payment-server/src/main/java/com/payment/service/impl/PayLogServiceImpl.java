package com.payment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.payment.entity.PayLog;
import com.payment.mapper.PayLogMapper;
import com.payment.service.PayLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class PayLogServiceImpl implements PayLogService {

    private final PayLogMapper payLogMapper;

    @Override
    public void log(String type, String orderNo, String request, String response) {
        try {
            PayLog payLog = new PayLog();
            payLog.setType(type);
            payLog.setOrderNo(orderNo);
            payLog.setRequest(request);
            payLog.setResponse(response);
            payLog.setCreatedAt(LocalDateTime.now());
            payLogMapper.insert(payLog);
        } catch (Exception e) {
            log.error("记录支付日志失败: ", e);
        }
    }

    @Override
    public Page<PayLog> listLogs(int page, int size, String type) {
        LambdaQueryWrapper<PayLog> wrapper = new LambdaQueryWrapper<>();
        if (type != null && !type.isEmpty()) {
            wrapper.eq(PayLog::getType, type);
        }
        wrapper.orderByDesc(PayLog::getCreatedAt);
        return payLogMapper.selectPage(new Page<>(page, size), wrapper);
    }
}
