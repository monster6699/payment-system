package com.payment.controller;

import com.payment.service.PayLogService;
import com.payment.service.PayService;
import com.payment.service.WechatPayService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.BufferedReader;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/api/pay/callback")
@RequiredArgsConstructor
public class CallbackController {

    private final PayService payService;
    private final WechatPayService wechatPayService;
    private final PayLogService payLogService;

    @PostMapping("/wechat")
    public ResponseEntity<Map<String, String>> wechatCallback(HttpServletRequest request) {
        try {
            String body;
            try (BufferedReader reader = request.getReader()) {
                body = reader.lines().collect(Collectors.joining());
            }

            String serialNo = request.getHeader("Wechatpay-Serial");
            String nonce = request.getHeader("Wechatpay-Nonce");
            String timestamp = request.getHeader("Wechatpay-Timestamp");
            String signature = request.getHeader("Wechatpay-Signature");

            log.info("收到微信支付回调: body={}", body);

            boolean verified = wechatPayService.verifyCallback(serialNo, nonce, timestamp, signature, body);
            if (!verified) {
                log.warn("微信回调验签失败");
                payLogService.log("WECHAT_CALLBACK", null, body, "验签失败");
                return ResponseEntity.status(401)
                        .body(Map.of("code", "FAIL", "message", "验签失败"));
            }

            /*
             * In production, parse the encrypted callback body:
             * 1. Decrypt resource.ciphertext with API v3 key
             * 2. Parse JSON to get out_trade_no, transaction_id, trade_state
             * For mock mode, accept a simple JSON body directly
             */
            Map<String, String> callbackData = parseSimpleCallback(body);
            payService.handleWechatCallback(callbackData);

            return ResponseEntity.ok(Map.of("code", "SUCCESS", "message", "成功"));
        } catch (Exception e) {
            log.error("处理微信回调异常: ", e);
            return ResponseEntity.status(500)
                    .body(Map.of("code", "FAIL", "message", e.getMessage()));
        }
    }

    private Map<String, String> parseSimpleCallback(String body) {
        Map<String, String> data = new HashMap<>();
        if (body == null || body.isEmpty()) return data;
        body = body.replaceAll("[{}\"]", "");
        for (String pair : body.split(",")) {
            String[] kv = pair.split(":", 2);
            if (kv.length == 2) {
                data.put(kv[0].trim(), kv[1].trim());
            }
        }
        return data;
    }
}
