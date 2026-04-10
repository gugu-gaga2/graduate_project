package com.example.smcom;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.example.smcom.mapper") //自动加载mapper下的接口，生成代理对象
public class SmcomApplication {
    public static void main(String[] args) {
        SpringApplication.run(SmcomApplication.class, args);
    }
}