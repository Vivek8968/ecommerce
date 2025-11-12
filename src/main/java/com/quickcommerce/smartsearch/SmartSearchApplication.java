package com.quickcommerce.smartsearch;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableCaching
@EnableAsync
@EnableScheduling
@EnableJpaRepositories(basePackages = "com.quickcommerce.smartsearch.repository.jpa")

public class SmartSearchApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmartSearchApplication.class, args);
    }
}