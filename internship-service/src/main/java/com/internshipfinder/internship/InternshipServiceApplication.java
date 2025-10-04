package com.internshipfinder.internship;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = {"com.internshipfinder.internship", "com.internshipfinder.common"})
@EnableDiscoveryClient
@EnableFeignClients
@EnableScheduling
public class InternshipServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(InternshipServiceApplication.class, args);
    }
}