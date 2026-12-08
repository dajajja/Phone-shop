package com.vueshop;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.vueshop.mapper")
public class VueshopApplication {

    public static void main(String[] args) {
        SpringApplication.run(VueshopApplication.class, args);
    }
}
