package com.microservices.attendanceservice.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "attendance")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Attendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @Column(nullable = false)
    private Long employeeId;


    @Column(nullable = false)
    private String month;


    @Column(nullable = false)
    private Integer daysAttended;


    @Column(nullable = false)
    private Integer totalWorkingDays;
}
