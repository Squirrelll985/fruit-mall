package com.fruitmall;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.fruitmall.mapper")
public class FruitMallApplication {

    public static void main(String[] args) {
        SpringApplication.run(FruitMallApplication.class, args);
    }
}
