package com.skillbox.eventify.web;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "com.skillbox.eventify")
@EntityScan(basePackages = "com.skillbox.eventify.domain.entity")
@EnableJpaRepositories(basePackages = "com.skillbox.eventify.persistence.repository")
public class EventBookingApplication {
    public static void main(String[] args) {
        SpringApplication.run(EventBookingApplication.class, args);
    }
}
