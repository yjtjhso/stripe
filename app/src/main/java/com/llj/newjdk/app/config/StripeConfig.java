package com.llj.newjdk.app.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix="stripe")
public class StripeConfig {

    //api密钥
    private String apiKey;

    //使用此密钥来验证事件是否来自 Stripe。您始终可以从接收端详情页面查看或轮换此密钥。
    private String webhookSecret;
}
