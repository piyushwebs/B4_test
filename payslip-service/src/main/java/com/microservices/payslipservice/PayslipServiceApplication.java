package com.microservices.payslipservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class PayslipServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(PayslipServiceApplication.class, args);
    }
}
