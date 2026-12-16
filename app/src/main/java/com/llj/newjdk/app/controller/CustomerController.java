package com.llj.newjdk.app.controller;//package com.llj.newjdk.stripe.controller;
//
//import com.llj.newjdk.stripe.config.StripeConfig;
//import com.llj.newjdk.stripe.dto.Customer;
//import com.llj.newjdk.stripe.service.CustomerService;
//import com.stripe.param.CustomerCreateParams;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.web.bind.annotation.RequestBody;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//
//import java.util.List;
//
//@RestController
//@RequestMapping("customer")
//public class CustomerController {
//    @Autowired
//    private StripeConfig stripeConfig;
//
//    @Autowired
//    private CustomerService customerService;
//
//    public List<Customer> queryAll(){
//        return customerService.queryAll();
//    }
//
//    /** 1. 创建客户，返回 cus_ 开头 ID，建议和自己库里的 userId 建立映射 */
//    @RequestMapping
//    public CustomerCreateParams create(@RequestBody Customer customer) {
//        return CustomerCreateParams.builder().setEmail(customer.getEmail()).setName(customer.getName())
//                .putMetadata("user_id", customer.getUserId()).build();
//
//    }
//}
