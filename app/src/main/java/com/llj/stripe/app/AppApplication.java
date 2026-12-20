package com.llj.stripe.app;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableAutoConfiguration
@MapperScan("com.llj.stripe.app.mapper")
@EnableDiscoveryClient
public class AppApplication {
    static void main(String[] args) {
        SpringApplication.run(AppApplication.class, args);
    }
}
