package com.llj.stripe.app.controller;

import com.llj.stripe.app.dto.Order;
import com.llj.stripe.app.service.OrderService;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.param.RefundCreateParams;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("order")
@Slf4j
public class OrderController {

    @Autowired
    private OrderService orderService;

    /**
     * 2. 创建 PaymentIntent。
     * amount 是最小货币单位的整数：美元 20.00 要传 2000，传成 20 就是 0.2 美元。
     * 用 automatic_payment_methods 让 Stripe 自己决定可用支付方式，不要再手写支付方式列表。
     */
    @RequestMapping("createPaymentIntent")
    public String createPaymentIntent(@RequestBody Order order) throws StripeException {
        return orderService.createPaymentIntent(order).toJson();
    }
    /** 3. 按 ID 查询，确认 status 是否 succeeded */
    @RequestMapping("retrievePaymentIntent/{paymentIntentId}")
    public String retrievePaymentIntent(@PathVariable String paymentIntentId) throws StripeException {
        return orderService.retrievePaymentIntent(paymentIntentId).toJson();
    }

    /** 4. 退款：传 amount 为部分退款，不传则全额退款 */
    @RequestMapping("refund")
    public String refund(@RequestParam String paymentIntentId, @RequestParam Long amount) throws StripeException {
        RefundCreateParams.Builder builder = RefundCreateParams.builder()
                .setPaymentIntent(paymentIntentId);
        if (amount != null) {
            builder.setAmount(amount);
        }
        return orderService.refund(paymentIntentId, amount).toJson();
    }

    /**
     * 商家直接收款：使用 Stripe-Account 请求头
     */
    @RequestMapping("createPaymentForMerchant")
    public String createPaymentForMerchant(@RequestBody Order order) throws StripeException {
        return orderService.createPaymentForMerchant(order).toJson();
    }
}
