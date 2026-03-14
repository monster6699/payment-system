package com.payment.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.payment.entity.PayLog;

public interface PayLogService {
    void log(String type, String orderNo, String request, String response);

    Page<PayLog> listLogs(int page, int size, String type);
}
