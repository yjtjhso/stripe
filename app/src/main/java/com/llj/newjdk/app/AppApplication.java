package com.llj.newjdk.app;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.llj.newjdk.stripe.mapper")
public class AppApplication {

    static void main(String[] args) {
        SpringApplication.run(AppApplication.class, args);
    }

}
