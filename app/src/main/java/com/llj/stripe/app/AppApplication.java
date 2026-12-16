package com.llj.stripe.app;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
//@EnableConfigurationProperties
@EnableAutoConfiguration
@MapperScan("com.llj.stripe.app.mapper")
public class AppApplication {
    static void main(String[] args) {
        SpringApplication.run(AppApplication.class, args);
    }
}
