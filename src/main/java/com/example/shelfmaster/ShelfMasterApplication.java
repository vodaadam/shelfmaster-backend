package com.example.shelfmaster;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;

@SpringBootApplication
public class ShelfMasterApplication {

    public static void main(String[] args) {
        ApplicationContext context = SpringApplication.run(ShelfMasterApplication.class, args);
    }

}
