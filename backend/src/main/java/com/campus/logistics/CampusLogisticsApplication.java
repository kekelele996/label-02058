package com.campus.logistics;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.campus.logistics.mapper")
public class CampusLogisticsApplication {
    public static void main(String[] args) {
        SpringApplication.run(CampusLogisticsApplication.class, args);
    }
}
