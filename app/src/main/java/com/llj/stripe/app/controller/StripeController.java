package com.llj.stripe.app.controller;

import com.llj.stripe.app.config.StripeConfig;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.PaymentIntent;
import com.stripe.net.Webhook;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("stripe")
@Slf4j
public class StripeController {

    @Autowired
    private StripeConfig stripeConfig;

    @PostMapping("webhooks")
    public ResponseEntity webhooks(@RequestBody String rawBody,
                                   @RequestHeader("Stripe-Signature") String sigHeader) {
        Event event;
        try {
            // rawBody 必须是未反序列化的原文，用对象重新拼 JSON 一定验签失败
            event = Webhook.constructEvent(rawBody, sigHeader, stripeConfig.getWebhookSecret());
        } catch (SignatureVerificationException e) {
            return ResponseEntity.badRequest().body("invalid signature");
        }
        log.info("webhooks -> 事件类型:{}", event.getType());
        switch (event.getType()) {
            case "checkout.session.completed":
            case "invoice.paid": {
                // 强类型取对象：SDK 已经从 JSON 里解析成 PaymentIntent
                PaymentIntent intent = getPaymentIntent(event);
                // 按 event.getId() 做幂等去重后，再开通权限、写订单
                log.info("PaymentIntent -> {}", intent);
                break;
            }
            case "invoice.payment_failed":
            case "customer.subscription.deleted":
                log.info("failed/cancel: {}", event.getId());
                break;

            case "payment_intent.succeeded":
                PaymentIntent intent = getPaymentIntent(event);
                if (intent != null) {
                    System.out.println("支付成功: " + intent.getId());
                    // TODO: 更新你系统里的订单状态
                }
                break;
            case "account.updated":
                // TODO: 商家 KYC 状态更新
                break;

            default:
                break;
        }
        return ResponseEntity.ok("ok");
    }

    private PaymentIntent getPaymentIntent(Event event) {
        return (PaymentIntent) event.getDataObjectDeserializer()
                .getObject()
                .orElse(null);
    }


}
