package com.llj.newjdk.app.controller;//package com.llj.newjdk.stripe.controller;
//
//import com.llj.newjdk.stripe.config.StripeConfig;
//import com.stripe.StripeClient;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//
//@RestController
//@RequestMapping("pay")
//public class PayController {
//
//    @Autowired
//    private StripeConfig stripeConfig;
//
//    @RequestMapping("show")
//    public String show(){
//        StripeClient client = StripeClient.builder().setApiKey(stripeConfig.getApiKey()).setConnectTimeout(3000).setReadTimeout(5000).build();
//        return "show";
//    }
//}
