package com.llj.stripe.app.config;

import com.stripe.StripeClient;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Data
@ConfigurationProperties(prefix = "stripe")
@Configuration
public class StripeConfig {

//    //api密钥
//    private String apiKey;

    //使用此密钥来验证事件是否来自 Stripe。您始终可以从接收端详情页面查看或轮换此密钥。
    private String webhookSecret;

    @Bean
    public StripeClient stripeClient(@Value("${stripe.api-key}") String apiKey) {
        return StripeClient.builder().setApiKey(apiKey).setConnectTimeout(30000).setReadTimeout(5000).build();
    }
}
