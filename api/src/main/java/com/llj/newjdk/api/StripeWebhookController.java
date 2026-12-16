package com.llj.newjdk.api;

import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.PaymentIntent;
import com.stripe.net.Webhook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class StripeWebhookController {
    private static final Logger log = LoggerFactory.getLogger(StripeWebhookController.class);

    @Value("${stripe.webhook-secret}")   // whsec_ 开头，不是 sk_ 密钥
    private String webhookSecret;

    @PostMapping("/api/webhooks/stripe")
    public ResponseEntity handle(@RequestBody String rawBody,
                                        @RequestHeader("Stripe-Signature") String sigHeader) {
        Event event;
        try {
            // rawBody 必须是未反序列化的原文，用对象重新拼 JSON 一定验签失败
            event = Webhook.constructEvent(rawBody, sigHeader, webhookSecret);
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
                System.out.println("paid: " + (intent != null ? intent.getId() : event.getId()));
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
