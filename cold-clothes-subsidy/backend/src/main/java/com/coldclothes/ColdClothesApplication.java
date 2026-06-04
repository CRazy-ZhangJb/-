package com.coldclothes;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 寒衣补助申请系统启动类
 */
@SpringBootApplication
@MapperScan("com.coldclothes.mapper")
public class ColdClothesApplication {

    public static void main(String[] args) {
        SpringApplication.run(ColdClothesApplication.class, args);
        System.out.println("========================================");
        System.out.println("寒衣补助申请系统启动成功!");
        System.out.println("接口文档: http://localhost:8080/api/doc.html");
        System.out.println("========================================");
    }
}