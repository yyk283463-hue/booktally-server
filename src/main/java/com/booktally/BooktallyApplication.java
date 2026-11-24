package com.booktally;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.booktally.mapper")
public class BooktallyApplication {
    public static void main(String[] args) {
        SpringApplication.run(BooktallyApplication.class, args);
    }
}
