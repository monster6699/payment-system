package com.payment.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "payment.wechat")
public class WechatPayConfig {
    private boolean enabled = false;
    private String appId;
    private String mchId;
    private String mchSerialNo;
    private String apiV3Key;
    private String privateKeyPath;
    private String notifyUrl;
}
