package com.llj.stripe.app.service;

import com.baomidou.mybatisplus.spring.repository.CrudRepository;
import com.llj.stripe.app.dto.Order;
import com.llj.stripe.app.mapper.OrderMapper;
import com.stripe.StripeClient;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.model.Refund;
import com.stripe.net.RequestOptions;
import com.stripe.param.PaymentIntentCreateParams;
import com.stripe.param.RefundCreateParams;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.UUID;

@Service
@Slf4j
@Transactional(rollbackFor = Exception.class)
public class OrderService extends CrudRepository<OrderMapper, Order> {
    @Autowired
    private StripeClient stripeClient;

    /**
     * 2. 创建 PaymentIntent。
     * amount 是最小货币单位的整数：美元 20.00 要传 2000，传成 20 就是 0.2 美元。
     * 用 automatic_payment_methods 让 Stripe 自己决定可用支付方式，不要再手写支付方式列表。
     */
    public PaymentIntent createPaymentIntent(@RequestBody Order order) throws StripeException {
        order.setId(UUID.randomUUID().toString().replaceAll("-", "").substring(0,32));
        log.info("start to createPaymentIntent, order={}", order);
        PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                .setAmount(order.getAmount())
                .setCurrency(order.getCurrency())
                .setCustomer(order.getCustomerId())
                .setDescription("Order #" + order.getId())
                .setAutomaticPaymentMethods(
                        PaymentIntentCreateParams.AutomaticPaymentMethods.builder()
                                .setEnabled(true)
                                .build())
                .putMetadata("order_id", order.getId())
                .build();

        // 幂等键：同一笔订单重试时传同一个值，Stripe 返回首次结果，不会重复建单或重复扣款
        RequestOptions options = RequestOptions.builder()
                .setIdempotencyKey("order-" + order.getId())
                .build();

        var od = stripeClient.paymentIntents().create(params, options);
        log.info("success to createPaymentIntent, order={}", od);
        order.setOrderId(od.getId());
        this.save(order);
        return od;
    }
    /** 3. 按 ID 查询，确认 status 是否 succeeded */
    public PaymentIntent retrievePaymentIntent(String paymentIntentId) throws StripeException {
        log.info("start to retrievePaymentIntent, id={}", paymentIntentId);
        return stripeClient.paymentIntents().retrieve(paymentIntentId);
    }

    /** 4. 退款：传 amount 为部分退款，不传则全额退款 */
    public Refund refund(String paymentIntentId, Long amount) throws StripeException {
        RefundCreateParams.Builder builder = RefundCreateParams.builder()
                .setPaymentIntent(paymentIntentId);
        if (amount != null) {
            builder.setAmount(amount);
        }
        return stripeClient.refunds().create(builder.build());
    }

    /**
     * 商家直接收款：使用 Stripe-Account 请求头
     */
    public PaymentIntent createPaymentForMerchant(Order order) throws StripeException {
        order.setId(UUID.randomUUID().toString().replaceAll("-", "").substring(0,32));
        log.info("start to createPaymentForMerchant, order={}", order);
        // 关键点：在请求选项中指定商家的子账户ID
        var requestOptions = RequestOptions.builder()
                .setStripeAccount(order.getMerchantAccountId())
                .build();
        var params = PaymentIntentCreateParams.builder()
                .setAmount(order.getAmount())
                .setCurrency(order.getCurrency())
                // 平台抽成金额（可选，此处抽取 10%）
                .setApplicationFeeAmount(order.getFeeAmount())
                // 自动支付方式
                .setAutomaticPaymentMethods(
                        PaymentIntentCreateParams.AutomaticPaymentMethods.builder()
                                .setEnabled(true)
                                .build()
                )
                .build();

        // 注意：这里调用 create 时传入 requestOptions，Payments 会直接记到商家账户名下
        var intent = stripeClient.v1().paymentIntents().create(params, requestOptions);
//        PaymentIntent intent = PaymentIntent.create(params, requestOptions);
        System.out.println("PaymentIntent ID: " + intent.getId());
        // 将 intent.getClientSecret() 返回给前端，用于 Stripe.js 确认支付
        order.setOrderId(intent.getId());
        this.save(order);
        return intent;
    }
}
