package com.llj.stripe.app.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.spring.repository.CrudRepository;
import com.llj.stripe.app.config.StripeConfig;
import com.llj.stripe.app.dto.Customer;
import com.llj.stripe.app.mapper.CustomerMapper;
import com.stripe.StripeClient;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.stripe.param.CustomerCreateParams;
import com.stripe.param.checkout.SessionCreateParams;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.UUID;

@Service
@Slf4j
@Transactional(rollbackFor = Exception.class)
public class CustomerService extends CrudRepository<CustomerMapper, Customer> {
    @Autowired
    private StripeClient stripeClient;

    public List<Customer> queryAll(){
        QueryWrapper<Customer> queryWrapper = new QueryWrapper();
        return this.baseMapper.selectList(queryWrapper);
    }
    /**
     * 1. 创建客户，返回 cus_ 开头 ID，建议和自己库里的 userId 建立映射
     *
     * @return
     */
    public com.stripe.model.Customer create(@RequestBody Customer customer) throws StripeException {
        customer.setId(UUID.randomUUID().toString().replaceAll("-", "").substring(0,32));
        log.info("start to create, customer={}", customer);
        CustomerCreateParams customerCreateParams = CustomerCreateParams.builder().setEmail(customer.getEmail()).setName(customer.getName())
                .putMetadata("user_id", customer.getId()).build();
        var cust = stripeClient.customers().create(customerCreateParams);
        customer.setCustId(cust.getId());
        this.save(customer);
        log.info("success to create, stripe customer={}", cust);
        return cust;
    }

    /** 5. 创建 Checkout 会话，返回的 url 交给前端跳转，卡号不经过你的服务器 */
    public Session createCheckoutSession(String priceId, String customerId,
                                         String successUrl, String cancelUrl) throws StripeException {
        SessionCreateParams params = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.SUBSCRIPTION)   // 一次性付款改成 PAYMENT
                .setCustomer(customerId)
                .addLineItem(SessionCreateParams.LineItem.builder()
                        .setPrice(priceId)          // 后台生成的 price_xxx
                        .setQuantity(1L)
                        .build())
                .setSuccessUrl(successUrl + "?session_id={CHECKOUT_SESSION_ID}")
                .setCancelUrl(cancelUrl)
                .build();
        return stripeClient.checkout().sessions().create(params);
    }
}
