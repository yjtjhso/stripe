package com.llj.stripe.app.controller;

import com.llj.stripe.app.dto.Customer;
import com.llj.stripe.app.service.CustomerService;
import com.stripe.exception.StripeException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("customer")
@Slf4j
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    /**
     * 1. 创建客户，返回 cus_ 开头 ID，建议和自己库里的 userId 建立映射
     *
     * @return
     */
    @RequestMapping("create")
    public String create(@RequestBody Customer customer) throws StripeException {
        return customerService.create(customer).toJson();
    }

    /** 5. 创建 Checkout 会话，返回的 url 交给前端跳转，卡号不经过你的服务器 */
    @RequestMapping("createCheckoutSession")
    public String createCheckoutSession(String priceId, String customerId,
                                         String successUrl, String cancelUrl) throws StripeException {
        return customerService.createCheckoutSession(priceId, customerId, successUrl, cancelUrl).toJson();
    }
}
