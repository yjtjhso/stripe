package com.llj.newjdk.app.controller;

import com.llj.newjdk.app.config.StripeConfig;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.PaymentIntent;
import com.stripe.net.Webhook;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
public class StripeWebhookController {
    @Autowired
    private StripeConfig stripeConfig;    // whsec_ 开头，不是 sk_ 密钥

    @PostMapping("/api/webhooks/stripe")
    public ResponseEntity handle(@RequestBody String rawBody,
                                        @RequestHeader("Stripe-Signature") String sigHeader) {
        Event event;
        try {
            // rawBody 必须是未反序列化的原文，用对象重新拼 JSON 一定验签失败
            event = Webhook.constructEvent(rawBody, sigHeader, stripeConfig.getWebhookSecret());
        } catch (SignatureVerificationException e) {
            return ResponseEntity.badRequest().body("invalid signature");
        }
        log.info("/api/webhooks/stripe -> 事件类型:{}", event.getType());
        switch (event.getType()) {
            case "checkout.session.completed":
            case "invoice.paid": {
                // 强类型取对象：SDK 已经从 JSON 里解析成 PaymentIntent
                PaymentIntent intent = (PaymentIntent) event
                        .getDataObjectDeserializer().getObject().orElse(null);
                // 按 event.getId() 做幂等去重后，再开通权限、写订单
                log.info("PaymentIntent -> {}", intent);
                break;
            }
            case "invoice.payment_failed":
            case "customer.subscription.deleted":
                System.out.println("failed/cancel: " + event.getId());
                break;
            default:
                break;
        }
        return ResponseEntity.ok("ok");
    }
}
