package com.rentguard;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableCaching
@EnableAsync
@EnableScheduling
public class RentGuardApplication {

    public static void main(String[] args) {
        SpringApplication.run(RentGuardApplication.class, args);
        System.out.println("========================================");
        System.out.println("  RentGuard Application Started");
        System.out.println("  API Docs: http://localhost:8888/api/doc.html");
        System.out.println("  Home: http://localhost:8888/api/home");
        System.out.println("========================================");
    }
}