package com.microservices.payslipservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PayslipDTO {

    private Long employeeId;
    private String employeeName;
    private String email;
    private String department;
    private String designation;

    private String month;
    private Integer daysAttended;
    private Integer totalWorkingDays;

    private Double basicSalary;


    private Double perDaySalary;


    private Double netSalary;


    private Double deduction;
}
