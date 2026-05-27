package com.microservices.payslipservice;

import com.microservices.payslipservice.dto.AttendanceDTO;
import com.microservices.payslipservice.dto.EmployeeDTO;
import com.microservices.payslipservice.dto.PayslipDTO;
import com.microservices.payslipservice.service.PayslipService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
@DisplayName("PayslipService Unit Tests")
class PayslipServiceTest {

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private PayslipService payslipService;

    private EmployeeDTO  sampleEmployee;
    private AttendanceDTO sampleAttendance;

    @BeforeEach
    void setUp() {
        // Inject URLs manually because @Value injection doesn't work in plain unit tests
        org.springframework.test.util.ReflectionTestUtils.setField(
                payslipService, "employeeServiceUrl",  "http://employee-service");
        org.springframework.test.util.ReflectionTestUtils.setField(
                payslipService, "attendanceServiceUrl", "http://attendance-service");

        sampleEmployee = new EmployeeDTO(
                1L, "Alice Johnson", "alice@company.com",
                "Engineering", "Software Engineer",
                60000.0, 26
        );

        sampleAttendance = new AttendanceDTO(
                1L, 1L, "2024-01", 24, 26
        );
    }


    @Test
    @DisplayName("generatePayslip: should return correct payslip when both services respond")
    void generatePayslip_ShouldReturnPayslip_WhenBothServicesRespond() {
        // Arrange
        when(restTemplate.getForObject(
                contains("/api/employees/1"), eq(EmployeeDTO.class)))
                .thenReturn(sampleEmployee);

        when(restTemplate.getForObject(
                contains("/api/attendance/employee/1/month/2024-01"), eq(AttendanceDTO.class)))
                .thenReturn(sampleAttendance);

        // Act
        PayslipDTO payslip = payslipService.generatePayslip(1L, "2024-01");

        // Assert
        assertNotNull(payslip, "Payslip should not be null");
        assertEquals(1L,              payslip.getEmployeeId());
        assertEquals("Alice Johnson", payslip.getEmployeeName());
        assertEquals("Engineering",   payslip.getDepartment());
        assertEquals("2024-01",       payslip.getMonth());
        assertEquals(24,              payslip.getDaysAttended());
        assertEquals(26,              payslip.getTotalWorkingDays());
        assertEquals(60000.0,         payslip.getBasicSalary());

        // perDaySalary = 60000 / 26 = 2307.69
        assertEquals(2307.69, payslip.getPerDaySalary(), 0.01);

        // netSalary = 2307.69 * 24 = 55384.62
        assertEquals(55384.62, payslip.getNetSalary(), 0.01);

        // deduction = 60000 - 55384.62 = 4615.38
        assertEquals(4615.38, payslip.getDeduction(), 0.01);
    }



    @Test
    @DisplayName("calculatePayslip: full attendance should yield full salary (no deduction)")
    void calculatePayslip_FullAttendance_ShouldYieldFullSalary() {
        // Arrange: 26 days attended out of 26
        AttendanceDTO fullAttendance = new AttendanceDTO(1L, 1L, "2024-01", 26, 26);

        // Act
        PayslipDTO payslip = payslipService.calculatePayslip(sampleEmployee, fullAttendance);

        // Assert
        assertEquals(60000.0, payslip.getNetSalary(), 0.01,
                "Net salary should equal basic salary when all days are attended");
        assertEquals(0.0, payslip.getDeduction(), 0.01,
                "Deduction should be 0 when fully attended");
    }

    @Test
    @DisplayName("calculatePayslip: zero attendance should yield zero net salary")
    void calculatePayslip_ZeroAttendance_ShouldYieldZeroNetSalary() {
        // Arrange: 0 days attended
        AttendanceDTO zeroAttendance = new AttendanceDTO(1L, 1L, "2024-01", 0, 26);

        // Act
        PayslipDTO payslip = payslipService.calculatePayslip(sampleEmployee, zeroAttendance);

        // Assert
        assertEquals(0.0, payslip.getNetSalary(), 0.01,
                "Net salary should be 0 when no days are attended");
        assertEquals(60000.0, payslip.getDeduction(), 0.01,
                "Deduction should equal full basic salary when no days attended");
    }

    @Test
    @DisplayName("calculatePayslip: partial attendance should proportionally calculate salary")
    void calculatePayslip_PartialAttendance_ShouldCalculateProportion() {
        // Arrange: 13 out of 26 days (50%)
        AttendanceDTO halfAttendance = new AttendanceDTO(1L, 1L, "2024-01", 13, 26);

        // Act
        PayslipDTO payslip = payslipService.calculatePayslip(sampleEmployee, halfAttendance);

        // Assert: expect 50% of 60000 = 30000
        assertEquals(30000.0, payslip.getNetSalary(), 0.01);
        assertEquals(30000.0, payslip.getDeduction(), 0.01);
    }

    @Test
    @DisplayName("calculatePayslip: should populate all employee and attendance fields in payslip")
    void calculatePayslip_ShouldPopulateAllFields() {
        // Act
        PayslipDTO payslip = payslipService.calculatePayslip(sampleEmployee, sampleAttendance);

        // Assert employee fields
        assertEquals("alice@company.com",   payslip.getEmail());
        assertEquals("Software Engineer",   payslip.getDesignation());

        // Assert attendance fields
        assertEquals("2024-01", payslip.getMonth());
        assertEquals(24,        payslip.getDaysAttended());
        assertEquals(26,        payslip.getTotalWorkingDays());
    }


    @Test
    @DisplayName("fetchEmployee: should call correct URL and return employee")
    void fetchEmployee_ShouldCallCorrectUrl() {
        // Arrange
        when(restTemplate.getForObject(
                eq("http://employee-service/api/employees/1"), eq(EmployeeDTO.class)))
                .thenReturn(sampleEmployee);

        // Act
        EmployeeDTO result = payslipService.fetchEmployee(1L);

        // Assert
        assertNotNull(result);
        assertEquals("Alice Johnson", result.getName());
        verify(restTemplate, times(1))
                .getForObject("http://employee-service/api/employees/1", EmployeeDTO.class);
    }

    @Test
    @DisplayName("fetchEmployee: should throw RuntimeException when employee not found (404)")
    void fetchEmployee_ShouldThrowException_WhenNotFound() {
        // Arrange
        when(restTemplate.getForObject(anyString(), eq(EmployeeDTO.class)))
                .thenThrow(HttpClientErrorException.NotFound.class);

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> payslipService.fetchEmployee(99L));

        assertTrue(exception.getMessage().contains("Employee not found"),
                "Exception message should mention 'Employee not found'");
    }



    @Test
    @DisplayName("fetchAttendance: should call correct URL and return attendance")
    void fetchAttendance_ShouldCallCorrectUrl() {
        // Arrange
        when(restTemplate.getForObject(
                eq("http://attendance-service/api/attendance/employee/1/month/2024-01"),
                eq(AttendanceDTO.class)))
                .thenReturn(sampleAttendance);

        // Act
        AttendanceDTO result = payslipService.fetchAttendance(1L, "2024-01");

        // Assert
        assertNotNull(result);
        assertEquals(24,       result.getDaysAttended());
        assertEquals("2024-01", result.getMonth());
        verify(restTemplate, times(1))
                .getForObject(
                        "http://attendance-service/api/attendance/employee/1/month/2024-01",
                        AttendanceDTO.class);
    }

    @Test
    @DisplayName("fetchAttendance: should throw RuntimeException when attendance not found (404)")
    void fetchAttendance_ShouldThrowException_WhenNotFound() {
        // Arrange
        when(restTemplate.getForObject(anyString(), eq(AttendanceDTO.class)))
                .thenThrow(HttpClientErrorException.NotFound.class);

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> payslipService.fetchAttendance(1L, "2024-02"));

        assertTrue(exception.getMessage().contains("Attendance not found"),
                "Exception message should mention 'Attendance not found'");
    }



    @Test
    @DisplayName("generatePayslip: should call employee-service and attendance-service exactly once each")
    void generatePayslip_ShouldCallBothServicesOnce() {
        // Arrange
        when(restTemplate.getForObject(contains("/api/employees/"),   eq(EmployeeDTO.class)))
                .thenReturn(sampleEmployee);
        when(restTemplate.getForObject(contains("/api/attendance/"),  eq(AttendanceDTO.class)))
                .thenReturn(sampleAttendance);

        // Act
        payslipService.generatePayslip(1L, "2024-01");

        // Assert: verify orchestration — each downstream service called exactly once
        verify(restTemplate, times(1))
                .getForObject(contains("/api/employees/1"),   eq(EmployeeDTO.class));
        verify(restTemplate, times(1))
                .getForObject(contains("/api/attendance/employee/1/month/2024-01"),
                              eq(AttendanceDTO.class));
    }
}
