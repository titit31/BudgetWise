package com.budgetwise;

import com.budgetwise.config.DotenvLoader;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BudgetWiseApplication {

    public static void main(String[] args) {
        // Load root .env environment variables before Spring Boot starts
        DotenvLoader.load();
        SpringApplication.run(BudgetWiseApplication.class, args);
    }
}
