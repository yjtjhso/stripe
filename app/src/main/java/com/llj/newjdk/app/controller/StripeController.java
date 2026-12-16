package com.llj.newjdk.app.controller;

import com.llj.newjdk.app.dto.Customer;
import com.llj.newjdk.app.dto.Order;
import com.llj.newjdk.app.service.CustomerService;
import com.llj.newjdk.app.service.OrderService;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.model.Refund;
import com.stripe.model.checkout.Session;
import com.stripe.param.RefundCreateParams;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("stripe")
public class StripeController {

    @Autowired
    private CustomerService customerService;
    @Autowired
    private OrderService orderService;

    /**
     * 1. 创建客户，返回 cus_ 开头 ID，建议和自己库里的 userId 建立映射
     *
     * @return
     */
    public com.stripe.model.Customer create(@RequestBody Customer customer) throws StripeException {
        return customerService.create(customer);
    }
    /**
     * 2. 创建 PaymentIntent。
     * amount 是最小货币单位的整数：美元 20.00 要传 2000，传成 20 就是 0.2 美元。
     * 用 automatic_payment_methods 让 Stripe 自己决定可用支付方式，不要再手写支付方式列表。
     */
//    @RequestMapping
    public PaymentIntent createPaymentIntent(@RequestBody Order order) throws StripeException {
        return orderService.createPaymentIntent(order);
    }
    /** 3. 按 ID 查询，确认 status 是否 succeeded */
    public PaymentIntent retrievePaymentIntent(String paymentIntentId) throws StripeException {
        return orderService.retrievePaymentIntent(paymentIntentId);
    }

    /** 4. 退款：传 amount 为部分退款，不传则全额退款 */
    public Refund refund(String paymentIntentId, Long amount) throws StripeException {
        RefundCreateParams.Builder builder = RefundCreateParams.builder()
                .setPaymentIntent(paymentIntentId);
        if (amount != null) {
            builder.setAmount(amount);
        }
        return orderService.refund(paymentIntentId, amount);
    }

    /** 5. 创建 Checkout 会话，返回的 url 交给前端跳转，卡号不经过你的服务器 */
    public Session createCheckoutSession(String priceId, String customerId,
                                         String successUrl, String cancelUrl) throws StripeException {
        return customerService.createCheckoutSession(priceId, customerId, successUrl, cancelUrl);
    }

}
