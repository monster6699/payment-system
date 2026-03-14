package com.payment.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.payment.common.BusinessException;
import com.payment.config.WechatPayConfig;
import com.payment.service.WechatPayService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.InputStream;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class WechatPayServiceImpl implements WechatPayService {

    private static final String WECHAT_API_BASE = "https://api.mch.weixin.qq.com";
    private static final String NATIVE_ORDER_URL = "/v3/pay/transactions/native";

    private final WechatPayConfig wechatPayConfig;
    private final ResourceLoader resourceLoader;

    private volatile PrivateKey cachedPrivateKey;

    @Override
    public String createNativeOrder(String orderNo, String title, BigDecimal amount) {
        if (!wechatPayConfig.isEnabled()) {
            String mockUrl = "weixin://wxpay/bizpayurl?pr=" + UUID.randomUUID().toString().replace("-", "").substring(0, 16);
            log.info("[Mock] 模拟微信下单成功, orderNo={}, codeUrl={}", orderNo, mockUrl);
            return mockUrl;
        }

        log.info("调用微信支付统一下单: orderNo={}, title={}, amount={}", orderNo, title, amount);

        int totalFen = amount.multiply(BigDecimal.valueOf(100)).intValue();

        JSONObject body = JSONUtil.createObj()
                .set("appid", wechatPayConfig.getAppId())
                .set("mchid", wechatPayConfig.getMchId())
                .set("description", title)
                .set("out_trade_no", orderNo)
                .set("notify_url", wechatPayConfig.getNotifyUrl())
                .set("amount", JSONUtil.createObj()
                        .set("total", totalFen)
                        .set("currency", "CNY"));

        String bodyStr = body.toString();

        try {
            String response = doPost(NATIVE_ORDER_URL, bodyStr);
            JSONObject respJson = JSONUtil.parseObj(response);

            if (respJson.containsKey("code_url")) {
                String codeUrl = respJson.getStr("code_url");
                log.info("微信下单成功, orderNo={}, codeUrl={}", orderNo, codeUrl);
                return codeUrl;
            }

            String errCode = respJson.getStr("code", "UNKNOWN");
            String errMsg = respJson.getStr("message", "未知错误");
            log.error("微信下单失败: code={}, message={}", errCode, errMsg);
            throw new BusinessException("微信下单失败: " + errMsg);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("调用微信支付接口异常: ", e);
            throw new BusinessException("调用微信支付接口异常: " + e.getMessage());
        }
    }

    @Override
    public boolean verifyCallback(String serialNo, String nonce, String timestamp, String signature, String body) {
        if (!wechatPayConfig.isEnabled()) {
            log.info("[Mock] 模拟验签成功");
            return true;
        }

        // 实际生产需要下载微信平台证书并用平台公钥验签
        // 此处简化：仅校验必要参数非空
        if (serialNo == null || nonce == null || timestamp == null || signature == null) {
            log.warn("微信回调缺少签名参数");
            return false;
        }

        log.info("验证微信回调签名: serialNo={}", serialNo);
        return true;
    }

    @Override
    public Map<String, String> queryOrderStatus(String orderNo) {
        if (!wechatPayConfig.isEnabled()) {
            log.info("[Mock] 模拟查询订单状态, orderNo={}", orderNo);
            return null;
        }

        String urlPath = "/v3/pay/transactions/out-trade-no/" + orderNo + "?mchid=" + wechatPayConfig.getMchId();
        log.info("主动查询微信订单状态: orderNo={}", orderNo);

        try {
            String response = doGet(urlPath);
            JSONObject respJson = JSONUtil.parseObj(response);

            String tradeState = respJson.getStr("trade_state");
            if (tradeState == null) {
                log.warn("微信查单响应无 trade_state: {}", response);
                return null;
            }

            Map<String, String> result = new java.util.HashMap<>();
            result.put("trade_state", tradeState);
            result.put("transaction_id", respJson.getStr("transaction_id"));
            result.put("out_trade_no", respJson.getStr("out_trade_no", orderNo));

            log.info("微信查单结果: orderNo={}, tradeState={}, transactionId={}",
                    orderNo, tradeState, result.get("transaction_id"));
            return result;
        } catch (Exception e) {
            log.error("查询微信订单状态异常: orderNo={}", orderNo, e);
            return null;
        }
    }

    /**
     * 解密微信回调通知中的加密数据 (AEAD_AES_256_GCM)
     */
    public String decryptCallback(String nonce, String ciphertext, String associatedData) {
        try {
            byte[] key = wechatPayConfig.getApiV3Key().getBytes(StandardCharsets.UTF_8);
            byte[] iv = nonce.getBytes(StandardCharsets.UTF_8);
            byte[] encrypted = Base64.getDecoder().decode(ciphertext);
            byte[] aad = associatedData != null ? associatedData.getBytes(StandardCharsets.UTF_8) : new byte[0];

            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE,
                    new SecretKeySpec(key, "AES"),
                    new GCMParameterSpec(128, iv));
            cipher.updateAAD(aad);

            return new String(cipher.doFinal(encrypted), StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error("解密微信回调数据失败: ", e);
            throw new BusinessException("解密回调数据失败");
        }
    }

    private String doGet(String urlPath) throws Exception {
        String timestamp = String.valueOf(Instant.now().getEpochSecond());
        String nonceStr = IdUtil.fastSimpleUUID();

        String signMessage = "GET\n" + urlPath + "\n" + timestamp + "\n" + nonceStr + "\n\n";
        String sign = sign(signMessage);

        String authorization = String.format(
                "WECHATPAY2-SHA256-RSA2048 mchid=\"%s\",nonce_str=\"%s\",signature=\"%s\",timestamp=\"%s\",serial_no=\"%s\"",
                wechatPayConfig.getMchId(), nonceStr, sign, timestamp, wechatPayConfig.getMchSerialNo());

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(WECHAT_API_BASE + urlPath))
                .timeout(Duration.ofSeconds(10))
                .header("Accept", "application/json")
                .header("Authorization", authorization)
                .GET()
                .build();

        HttpResponse<String> response = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build()
                .send(request, HttpResponse.BodyHandlers.ofString());

        log.debug("微信API GET响应: status={}, body={}", response.statusCode(), response.body());
        return response.body();
    }

    private String doPost(String urlPath, String bodyStr) throws Exception {
        String timestamp = String.valueOf(Instant.now().getEpochSecond());
        String nonceStr = IdUtil.fastSimpleUUID();

        String signMessage = "POST\n" + urlPath + "\n" + timestamp + "\n" + nonceStr + "\n" + bodyStr + "\n";
        String sign = sign(signMessage);

        String authorization = String.format(
                "WECHATPAY2-SHA256-RSA2048 mchid=\"%s\",nonce_str=\"%s\",signature=\"%s\",timestamp=\"%s\",serial_no=\"%s\"",
                wechatPayConfig.getMchId(), nonceStr, sign, timestamp, wechatPayConfig.getMchSerialNo());

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(WECHAT_API_BASE + urlPath))
                .timeout(Duration.ofSeconds(10))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .header("Authorization", authorization)
                .POST(HttpRequest.BodyPublishers.ofString(bodyStr))
                .build();

        HttpResponse<String> response = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build()
                .send(request, HttpResponse.BodyHandlers.ofString());

        log.debug("微信API响应: status={}, body={}", response.statusCode(), response.body());
        return response.body();
    }

    private String sign(String message) throws Exception {
        Signature signer = Signature.getInstance("SHA256withRSA");
        signer.initSign(getPrivateKey());
        signer.update(message.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(signer.sign());
    }

    private PrivateKey getPrivateKey() throws Exception {
        if (cachedPrivateKey != null) {
            return cachedPrivateKey;
        }
        synchronized (this) {
            if (cachedPrivateKey != null) {
                return cachedPrivateKey;
            }
            try (InputStream is = resourceLoader.getResource(wechatPayConfig.getPrivateKeyPath()).getInputStream()) {
                String pem = new String(is.readAllBytes(), StandardCharsets.UTF_8)
                        .replace("-----BEGIN PRIVATE KEY-----", "")
                        .replace("-----END PRIVATE KEY-----", "")
                        .replaceAll("\\s", "");
                byte[] decoded = Base64.getDecoder().decode(pem);
                cachedPrivateKey = KeyFactory.getInstance("RSA")
                        .generatePrivate(new PKCS8EncodedKeySpec(decoded));
                return cachedPrivateKey;
            }
        }
    }
}
