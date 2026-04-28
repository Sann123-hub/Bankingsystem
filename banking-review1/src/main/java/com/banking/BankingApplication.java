package com.banking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BankingApplication {
    public static void main(String[] args) {
        SpringApplication.run(BankingApplication.class, args);
        System.out.println("==============================================");
        System.out.println("  Banking System Started!");
        System.out.println("  URL   : http://localhost:8080");
        System.out.println("  H2 DB : http://localhost:8080/h2-console");
        System.out.println("==============================================");
    }
}
