package com.doig.evennum1;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class EvenNum1Application {

    public static void main(String[] args) {
        SpringApplication.run(EvenNum1Application.class, args);
    }
}
