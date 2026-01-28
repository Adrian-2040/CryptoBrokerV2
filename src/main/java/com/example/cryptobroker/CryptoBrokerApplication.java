package com.example.cryptobroker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Główna klasa startowa aplikacji Spring Boot + Camunda
 */
@SpringBootApplication
public class CryptoBrokerApplication {
    public static void main(String[] args) {
        SpringApplication.run(CryptoBrokerApplication.class, args);
    }
}