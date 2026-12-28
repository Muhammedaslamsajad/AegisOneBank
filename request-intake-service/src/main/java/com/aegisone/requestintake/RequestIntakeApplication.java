package com.aegisone.requestintake;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class RequestIntakeApplication {

    public static void main(String[] args) {
        SpringApplication.run(RequestIntakeApplication.class, args);
    }
}
