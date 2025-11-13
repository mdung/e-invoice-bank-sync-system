package com.company.einvoice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class InvoiceBankBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(InvoiceBankBackendApplication.class, args);
    }
}

