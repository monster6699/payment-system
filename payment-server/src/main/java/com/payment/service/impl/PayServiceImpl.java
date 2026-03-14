package com.payment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.payment.common.BusinessException;
import com.payment.dto.CreatePayRequest;
import com.payment.entity.PayOrder;
import com.payment.entity.PayTransaction;
import com.payment.mapper.PayTransactionMapper;
import com.payment.service.OrderService;
import com.payment.service.PayLogService;
import com.payment.service.PayService;
import com.payment.service.WechatPayService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PayServiceImpl implements PayService {

    private final PayTransactionMapper transactionMapper;
    private final OrderService orderService;
    private final WechatPayService wechatPayService;
    private final PayLogService payLogService;

    @Override
    @Transactional
    public PayTransaction createPay(CreatePayRequest request) {
        String orderNo = request.getOrderNo();
        PayOrder order = orderService.getByOrderNo(orderNo);

        if (!PayOrder.STATUS_CREATED.equals(order.getStatus())) {
            throw new BusinessException("订单状态不允许发起支付, 当前状态: " + order.getStatus());
        }

        // Check for existing pending transaction (idempotent)
        LambdaQueryWrapper<PayTransaction> existWrapper = new LambdaQueryWrapper<>();
        existWrapper.eq(PayTransaction::getOrderNo, orderNo)
                .eq(PayTransaction::getStatus, PayTransaction.STATUS_PENDING);
        PayTransaction existing = transactionMapper.selectOne(existWrapper);
        if (existing != null) {
            log.info("订单已有待支付交易, 返回已有记录: {}", orderNo);
            return existing;
        }

        String codeUrl = wechatPayService.createNativeOrder(orderNo, order.getTitle(), order.getAmount());

        PayTransaction transaction = new PayTransaction();
        transaction.setOrderNo(orderNo);
        transaction.setPayType(request.getPayType());
        transaction.setStatus(PayTransaction.STATUS_PENDING);
        transaction.setAmount(order.getAmount());
        transaction.setCodeUrl(codeUrl);
        transaction.setCreatedAt(LocalDateTime.now());
        transactionMapper.insert(transaction);

        orderService.updateStatus(orderNo, PayOrder.STATUS_PAYING);

        payLogService.log("CREATE_PAY", orderNo,
                String.format("{\"orderNo\":\"%s\",\"payType\":\"%s\"}", orderNo, request.getPayType()),
                String.format("{\"codeUrl\":\"%s\"}", codeUrl));

        log.info("创建支付成功: orderNo={}, codeUrl={}", orderNo, codeUrl);
        return transaction;
    }

    @Override
    @Transactional
    public PayTransaction getPayStatus(String orderNo) {
        LambdaQueryWrapper<PayTransaction> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PayTransaction::getOrderNo, orderNo)
                .orderByDesc(PayTransaction::getCreatedAt)
                .last("LIMIT 1");
        PayTransaction tx = transactionMapper.selectOne(wrapper);

        if (tx != null && PayTransaction.STATUS_PENDING.equals(tx.getStatus())) {
            Map<String, String> wxResult = wechatPayService.queryOrderStatus(orderNo);
            if (wxResult != null && "SUCCESS".equals(wxResult.get("trade_state"))) {
                log.info("微信查单: 订单已支付, 同步更新本地状态, orderNo={}", orderNo);
                tx.setTransactionId(wxResult.get("transaction_id"));
                tx.setStatus(PayTransaction.STATUS_SUCCESS);
                transactionMapper.updateById(tx);
                orderService.updateStatus(orderNo, PayOrder.STATUS_PAID);

                payLogService.log("QUERY_ORDER", orderNo,
                        wxResult.toString(),
                        "{\"code\":200,\"msg\":\"主动查单同步成功\"}");
            }
        }

        return tx;
    }

    @Override
    @Transactional
    public void handleWechatCallback(Map<String, String> callbackData) {
        String orderNo = callbackData.get("out_trade_no");
        String transactionId = callbackData.get("transaction_id");
        String tradeState = callbackData.get("trade_state");

        log.info("处理微信回调: orderNo={}, transactionId={}, tradeState={}", orderNo, transactionId, tradeState);

        if (orderNo == null || orderNo.isEmpty()) {
            throw new BusinessException("回调数据缺少 out_trade_no");
        }

        PayOrder order = orderService.getByOrderNo(orderNo);

        // Idempotent: skip if already paid
        if (PayOrder.STATUS_PAID.equals(order.getStatus())) {
            log.info("订单已支付, 跳过回调处理: {}", orderNo);
            return;
        }

        if ("SUCCESS".equals(tradeState)) {
            LambdaQueryWrapper<PayTransaction> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(PayTransaction::getOrderNo, orderNo)
                    .eq(PayTransaction::getStatus, PayTransaction.STATUS_PENDING)
                    .last("LIMIT 1");
            PayTransaction tx = transactionMapper.selectOne(queryWrapper);
            if (tx != null) {
                tx.setTransactionId(transactionId);
                tx.setStatus(PayTransaction.STATUS_SUCCESS);
                transactionMapper.updateById(tx);
            }

            orderService.updateStatus(orderNo, PayOrder.STATUS_PAID);

            payLogService.log("WECHAT_CALLBACK", orderNo,
                    callbackData.toString(),
                    "{\"code\":200,\"msg\":\"success\"}");
        } else {
            log.warn("微信回调: 支付未成功, tradeState={}", tradeState);
        }
    }

    @Override
    @Transactional
    public String mockCallback(String orderNo) {
        PayOrder order = orderService.getByOrderNo(orderNo);
        if (PayOrder.STATUS_PAID.equals(order.getStatus())) {
            return "订单已支付";
        }
        if (!PayOrder.STATUS_PAYING.equals(order.getStatus())) {
            throw new BusinessException("订单状态不正确, 无法模拟回调, 当前状态: " + order.getStatus());
        }

        String mockTransactionId = "MOCK" + UUID.randomUUID().toString().replace("-", "").substring(0, 20);

        Map<String, String> callbackData = Map.of(
                "out_trade_no", orderNo,
                "transaction_id", mockTransactionId,
                "trade_state", "SUCCESS"
        );
        handleWechatCallback(callbackData);
        return "模拟回调成功, 订单已支付";
    }
}
