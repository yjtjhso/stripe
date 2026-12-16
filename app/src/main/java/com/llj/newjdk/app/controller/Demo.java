package com.llj.newjdk.app.controller;//package com.llj.newjdk.stripe.controller;
//
//import com.llj.newjdk.stripe.config.StripeConfig;
//import com.llj.newjdk.stripe.dto.Customer;
//import com.llj.newjdk.stripe.dto.Order;
//import com.stripe.exception.StripeException;
//import com.stripe.model.PaymentIntent;
//import com.stripe.model.Refund;
//
//public class Demo {
//    static void main() {
//        StripeConfig config = new StripeConfig();
//        config.setApiKey("sk_test_51UmPbNBONI6Ikdc1SrXohvTxlUWnDfTesgXxK90hVktDVGRNYKv6yNuyuNeYoLP0PNRIRo8OybP2s1ReZFi7jFj500MDF99AHM");
//        StripeController demo = new StripeController(config);
//        try {
//            Customer customer1 = new Customer();
//            customer1.setEmail("llj@llj.com");
//            customer1.setName("llj");
//            customer1.setUserId("llj01");
//            com.stripe.model.Customer customer = demo.create(customer1);
//            System.out.println("customer.id      = " + customer.getId());
//
//            Order order = new Order();
//            order.setAmount(2000);
//            order.setCurrency("USD");
//            order.setCustomerId(customer.getId());
//            order.setOrderId("order01");
//            PaymentIntent intent = demo.createPaymentIntent(order);
//            System.out.println("paymentIntent.id = " + intent.getId());
//            // client_secret 交给前端，由前端 confirmPayment 完成支付确认
//            System.out.println("client_secret    = " + intent.getClientSecret());
//
//            PaymentIntent fetched = demo.retrievePaymentIntent(intent.getId());
//            System.out.println("status           = " + fetched.getStatus());
//
//            Refund refund = demo.refund(intent.getId(), 500L);
//            System.out.println("refund.id        = " + refund.getId());
//        } catch (StripeException e) {
//            System.err.println("Stripe 调用失败：HTTP " + e.getStatusCode()
//                    + " code=" + e.getCode() + " msg=" + e.getMessage());
//        }
//    }
//}
