package com.atlush;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 论文引用树应用主启动类
 */
@SpringBootApplication
@MapperScan("com.atlush.mapper")
public class CitationTreeApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(CitationTreeApplication.class, args);
    }
}
