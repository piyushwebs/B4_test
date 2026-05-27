package com.microservices.employeeservice;

import com.microservices.employeeservice.model.Employee;
import com.microservices.employeeservice.repository.EmployeeRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@EnableDiscoveryClient
public class EmployeeServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(EmployeeServiceApplication.class, args);
    }

    /**
     * Seed initial employee data on startup
     */
    @Bean
    CommandLineRunner seedData(EmployeeRepository repository) {
        return args -> {
            repository.save(new Employee(null, "Alice Johnson", "alice@company.com",
                    "Engineering", "Software Engineer", 60000.0, 26));
            repository.save(new Employee(null, "Bob Smith", "bob@company.com",
                    "HR", "HR Manager", 50000.0, 26));
            repository.save(new Employee(null, "Carol White", "carol@company.com",
                    "Finance", "Financial Analyst", 55000.0, 26));
            System.out.println("✅ Employee data seeded successfully.");
        };
    }
}
