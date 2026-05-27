package com.microservices.attendanceservice.service;

import com.microservices.attendanceservice.model.Attendance;
import com.microservices.attendanceservice.repository.AttendanceRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;

    public AttendanceService(AttendanceRepository attendanceRepository) {
        this.attendanceRepository = attendanceRepository;
    }

    public Attendance saveAttendance(Attendance attendance) {
        return attendanceRepository.save(attendance);
    }

    public List<Attendance> getAllAttendance() {
        return attendanceRepository.findAll();
    }

    public List<Attendance> getAttendanceByEmployeeId(Long employeeId) {
        return attendanceRepository.findByEmployeeId(employeeId);
    }


    public Optional<Attendance> getAttendanceByEmployeeIdAndMonth(Long employeeId, String month) {
        return attendanceRepository.findByEmployeeIdAndMonth(employeeId, month);
    }

    public Attendance updateAttendance(Long id, Attendance updated) {
        return attendanceRepository.findById(id).map(existing -> {
            existing.setDaysAttended(updated.getDaysAttended());
            existing.setTotalWorkingDays(updated.getTotalWorkingDays());
            existing.setMonth(updated.getMonth());
            return attendanceRepository.save(existing);
        }).orElseThrow(() -> new RuntimeException("Attendance record not found with id: " + id));
    }
}
