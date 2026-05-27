package com.microservices.payslipservice.service;

import com.microservices.payslipservice.dto.AttendanceDTO;
import com.microservices.payslipservice.dto.EmployeeDTO;
import com.microservices.payslipservice.dto.PayslipDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;


@Service
public class PayslipService {

    private final RestTemplate restTemplate;

    @Value("${services.employee-service.url}")
    private String employeeServiceUrl;

    @Value("${services.attendance-service.url}")
    private String attendanceServiceUrl;

    public PayslipService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }


    public PayslipDTO generatePayslip(Long employeeId, String month) {

        EmployeeDTO employee = fetchEmployee(employeeId);

        AttendanceDTO attendance = fetchAttendance(employeeId, month);

        return calculatePayslip(employee, attendance);
    }


    public EmployeeDTO fetchEmployee(Long employeeId) {
        String url = employeeServiceUrl + "/api/employees/" + employeeId;
        try {
            return restTemplate.getForObject(url, EmployeeDTO.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new RuntimeException("Employee not found with id: " + employeeId);
        }
    }


    public AttendanceDTO fetchAttendance(Long employeeId, String month) {
        String url = attendanceServiceUrl + "/api/attendance/employee/" + employeeId + "/month/" + month;
        try {
            return restTemplate.getForObject(url, AttendanceDTO.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new RuntimeException(
                    "Attendance not found for employee " + employeeId + " in month: " + month);
        }
    }


    public PayslipDTO calculatePayslip(EmployeeDTO employee, AttendanceDTO attendance) {
        double basicSalary      = employee.getBasicSalary();
        int    totalWorkingDays = attendance.getTotalWorkingDays();
        int    daysAttended     = attendance.getDaysAttended();

        double perDaySalary = basicSalary / totalWorkingDays;
        double netSalary    = Math.round(perDaySalary * daysAttended * 100.0) / 100.0;
        double deduction    = Math.round((basicSalary - netSalary) * 100.0) / 100.0;

        return PayslipDTO.builder()
                .employeeId(employee.getId())
                .employeeName(employee.getName())
                .email(employee.getEmail())
                .department(employee.getDepartment())
                .designation(employee.getDesignation())
                .month(attendance.getMonth())
                .daysAttended(daysAttended)
                .totalWorkingDays(totalWorkingDays)
                .basicSalary(basicSalary)
                .perDaySalary(Math.round(perDaySalary * 100.0) / 100.0)
                .netSalary(netSalary)
                .deduction(deduction)
                .build();
    }
}
