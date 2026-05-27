# 🏢 Employee Payslip Microservices System

A Spring Boot microservices architecture for managing employee payslip calculation
based on monthly attendance.

---

## 📐 Architecture Overview

```
                          ┌─────────────────────┐
                          │   Eureka Server      │
                          │   Port: 9761         │
                          │  (Service Registry)  │
                          └─────────┬───────────┘
                                    │ registers
         ┌──────────────────────────┼──────────────────────────┐
         │                          │                          │
┌────────▼────────┐      ┌─────────▼──────────┐    ┌─────────▼──────────┐
│ Employee Service│      │  Payslip Service   │    │Attendance Service  │
│   Port: 8080    │◄─────│   Port: 8081       │───►│   Port: 8082       │
│  (CRUD - H2 DB) │      │  (ORCHESTRATOR)    │    │  (CRUD - H2 DB)    │
└─────────────────┘      └────────────────────┘    └────────────────────┘
         ▲                         ▲                         ▲
         │                         │                         │
         └─────────────────────────┴─────────────────────────┘
                                   │ routes
                         ┌─────────▼──────────┐
                         │    API Gateway      │
                         │   Port: 9090        │
                         │(Spring Cloud GW)    │
                         └────────────────────┘
                                   ▲
                              HTTP Clients
```

---

## 🧩 Services

| Service            | Port | Role                                        |
|--------------------|------|---------------------------------------------|
| `eureka-server`    | 9761 | Service discovery & registration            |
| `api-gateway`      | 9090 | Single entry point, routes to services      |
| `employee-service` | 8080 | Stores & manages employee details           |
| `attendance-service`| 8082| Stores monthly attendance per employee      |
| `payslip-service`  | 8081 | **Orchestrator** — calculates monthly salary|

---

## 💰 Salary Calculation Formula

```
perDaySalary = basicSalary / totalWorkingDays
netSalary    = perDaySalary × daysAttended
deduction    = basicSalary  - netSalary
```

**Example:** Basic = ₹60,000 | Working days = 26 | Attended = 24
- perDaySalary = 60000 / 26 = ₹2307.69
- netSalary    = 2307.69 × 24 = ₹55,384.62
- deduction    = 60000 - 55384.62 = ₹4,615.38

---

## 🚀 Running the Project

### Prerequisites
- Java 17+
- Maven 3.8+

### Startup Order (important!)

```bash
# 1. Start Eureka Server first
cd eureka-server && mvn spring-boot:run

# 2. Start Employee Service
cd employee-service && mvn spring-boot:run

# 3. Start Attendance Service
cd attendance-service && mvn spring-boot:run

# 4. Start Payslip Service
cd payslip-service && mvn spring-boot:run

# 5. Start API Gateway last
cd api-gateway && mvn spring-boot:run
```

---

## 🔗 API Endpoints

All requests go through the **API Gateway** on port `9090`.

### Employee Service
| Method | URL                                    | Description           |
|--------|----------------------------------------|-----------------------|
| GET    | `/api/employees`                       | Get all employees     |
| GET    | `/api/employees/{id}`                  | Get employee by ID    |
| POST   | `/api/employees`                       | Create employee       |
| PUT    | `/api/employees/{id}`                  | Update employee       |
| DELETE | `/api/employees/{id}`                  | Delete employee       |

### Attendance Service
| Method | URL                                              | Description               |
|--------|--------------------------------------------------|---------------------------|
| GET    | `/api/attendance`                                | Get all records           |
| GET    | `/api/attendance/employee/{id}`                  | By employee               |
| GET    | `/api/attendance/employee/{id}/month/{month}`    | By employee + month       |
| POST   | `/api/attendance`                                | Record attendance         |
| PUT    | `/api/attendance/{id}`                           | Update record             |

### Payslip Service (Orchestrator)
| Method | URL                                          | Description            |
|--------|----------------------------------------------|------------------------|
| GET    | `/api/payslip/{employeeId}/month/{month}`    | Generate payslip       |

---

## 📋 Sample Requests

### Create Employee
```json
POST http://localhost:9090/api/employees
{
  "name": "John Doe",
  "email": "john@company.com",
  "department": "Engineering",
  "designation": "Senior Developer",
  "basicSalary": 75000,
  "totalWorkingDays": 26
}
```

### Record Attendance
```json
POST http://localhost:9090/api/attendance
{
  "employeeId": 1,
  "month": "2024-01",
  "daysAttended": 22,
  "totalWorkingDays": 26
}
```

### Generate Payslip
```
GET http://localhost:9090/api/payslip/1/month/2024-01
```

### Sample Payslip Response
```json
{
  "employeeId": 1,
  "employeeName": "Alice Johnson",
  "email": "alice@company.com",
  "department": "Engineering",
  "designation": "Software Engineer",
  "month": "2024-01",
  "daysAttended": 24,
  "totalWorkingDays": 26,
  "basicSalary": 60000.0,
  "perDaySalary": 2307.69,
  "netSalary": 55384.62,
  "deduction": 4615.38
}
```

---

## 🔍 Useful URLs

| URL                                          | Description              |
|----------------------------------------------|--------------------------|
| http://localhost:9761                         | Eureka Dashboard         |
| http://localhost:8080/h2-console              | Employee H2 Console      |
| http://localhost:8082/h2-console              | Attendance H2 Console    |

---

## 🧪 Running Unit Tests

```bash
cd payslip-service
mvn test
```

### Test Coverage (PayslipServiceTest)
| Test Case | Description |
|-----------|-------------|
| `generatePayslip_ShouldReturnPayslip_WhenBothServicesRespond` | Happy path with mocked employee + attendance |
| `calculatePayslip_FullAttendance_ShouldYieldFullSalary`       | Full attendance = full salary, zero deduction |
| `calculatePayslip_ZeroAttendance_ShouldYieldZeroNetSalary`    | No attendance = zero salary |
| `calculatePayslip_PartialAttendance_ShouldCalculateProportion`| 50% attendance = 50% salary |
| `calculatePayslip_ShouldPopulateAllFields`                     | All DTO fields populated correctly |
| `fetchEmployee_ShouldCallCorrectUrl`                           | Correct URL used for employee-service |
| `fetchEmployee_ShouldThrowException_WhenNotFound`              | 404 from employee-service raises RuntimeException |
| `fetchAttendance_ShouldCallCorrectUrl`                         | Correct URL for attendance-service |
| `fetchAttendance_ShouldThrowException_WhenNotFound`            | 404 from attendance-service raises RuntimeException |
| `generatePayslip_ShouldCallBothServicesOnce`                   | Orchestration verified — each service called once |
