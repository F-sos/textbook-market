package com.campus.textbook;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 校园二手教材交易系统 —— 启动类
 *
 * <p>技术栈：Spring Boot 3 + Spring MVC + Thymeleaf + MyBatis-Plus + MySQL 8</p>
 */
@SpringBootApplication
@MapperScan("com.campus.textbook.mapper")
public class TextbookMarketApplication {

    public static void main(String[] args) {
        SpringApplication.run(TextbookMarketApplication.class, args);
    }
}
