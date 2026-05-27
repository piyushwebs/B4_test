package com.microservices.attendanceservice;

import com.microservices.attendanceservice.model.Attendance;
import com.microservices.attendanceservice.repository.AttendanceRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@EnableDiscoveryClient
public class AttendanceServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AttendanceServiceApplication.class, args);
    }

    /**
     * Seed attendance data: employee IDs match the seeded employees in EmployeeService
     */
    @Bean
    CommandLineRunner seedAttendance(AttendanceRepository repository) {
        return args -> {
            // Alice attended 24 out of 26 days in January 2024
            repository.save(new Attendance(null, 1L, "2024-01", 24, 26));
            // Bob attended 20 out of 26 days in January 2024
            repository.save(new Attendance(null, 2L, "2024-01", 20, 26));
            // Carol attended 26 out of 26 days in January 2024
            repository.save(new Attendance(null, 3L, "2024-01", 26, 26));
            System.out.println("✅ Attendance data seeded successfully.");
        };
    }
}
