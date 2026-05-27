package com.microservices.attendanceservice.controller;

import com.microservices.attendanceservice.model.Attendance;
import com.microservices.attendanceservice.service.AttendanceService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }


    @PostMapping
    public ResponseEntity<Attendance> recordAttendance(@RequestBody Attendance attendance) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(attendanceService.saveAttendance(attendance));
    }


    @GetMapping
    public ResponseEntity<List<Attendance>> getAllAttendance() {
        return ResponseEntity.ok(attendanceService.getAllAttendance());
    }


    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<Attendance>> getByEmployee(@PathVariable Long employeeId) {
        return ResponseEntity.ok(attendanceService.getAttendanceByEmployeeId(employeeId));
    }


    @GetMapping("/employee/{employeeId}/month/{month}")
    public ResponseEntity<Attendance> getByEmployeeAndMonth(@PathVariable Long employeeId,
                                                             @PathVariable String month) {
        return attendanceService.getAttendanceByEmployeeIdAndMonth(employeeId, month)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }


    @PutMapping("/{id}")
    public ResponseEntity<Attendance> updateAttendance(@PathVariable Long id,
                                                        @RequestBody Attendance attendance) {
        try {
            return ResponseEntity.ok(attendanceService.updateAttendance(id, attendance));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
