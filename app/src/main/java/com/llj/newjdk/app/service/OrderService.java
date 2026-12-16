package com.llj.newjdk.app.service;

import com.baomidou.mybatisplus.spring.repository.CrudRepository;
import com.llj.newjdk.app.config.StripeConfig;
import com.llj.newjdk.app.dto.Order;
import com.llj.newjdk.app.mapper.OrderMapper;
import com.stripe.StripeClient;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.model.Refund;
import com.stripe.net.RequestOptions;
import com.stripe.param.PaymentIntentCreateParams;
import com.stripe.param.RefundCreateParams;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

@Service
public class OrderService extends CrudRepository<OrderMapper, Order> {
    @Autowired
    private StripeConfig stripeConfig;
    private StripeClient client() {
        return StripeClient.builder().setApiKey(stripeConfig.getApiKey()).setConnectTimeout(30000).setReadTimeout(5000).build();
    }

    /**
     * 2. 创建 PaymentIntent。
     * amount 是最小货币单位的整数：美元 20.00 要传 2000，传成 20 就是 0.2 美元。
     * 用 automatic_payment_methods 让 Stripe 自己决定可用支付方式，不要再手写支付方式列表。
     */
//    @RequestMapping
    public PaymentIntent createPaymentIntent(@RequestBody Order order) throws StripeException {
        PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                .setAmount(order.getAmount())
                .setCurrency(order.getCurrency())
                .setCustomer(order.getCustomerId())
                .setDescription("Order #" + order.getOrderId())
                .setAutomaticPaymentMethods(
                        PaymentIntentCreateParams.AutomaticPaymentMethods.builder()
                                .setEnabled(true)
                                .build())
                .putMetadata("order_id", order.getOrderId())
                .build();

        // 幂等键：同一笔订单重试时传同一个值，Stripe 返回首次结果，不会重复建单或重复扣款
        RequestOptions options = RequestOptions.builder()
                .setIdempotencyKey("order-" + order.getOrderId())
                .build();

        return client().paymentIntents().create(params, options);
    }
    /** 3. 按 ID 查询，确认 status 是否 succeeded */
    public PaymentIntent retrievePaymentIntent(String paymentIntentId) throws StripeException {
        return client().paymentIntents().retrieve(paymentIntentId);
    }

    /** 4. 退款：传 amount 为部分退款，不传则全额退款 */
    public Refund refund(String paymentIntentId, Long amount) throws StripeException {
        RefundCreateParams.Builder builder = RefundCreateParams.builder()
                .setPaymentIntent(paymentIntentId);
        if (amount != null) {
            builder.setAmount(amount);
        }
        return client().refunds().create(builder.build());
    }
}
