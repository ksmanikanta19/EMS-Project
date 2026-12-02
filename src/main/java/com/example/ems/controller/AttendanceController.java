package com.example.ems.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.ems.dto.AttendancePercentageResponse;
import com.example.ems.dto.AttendanceRequestDto;
import com.example.ems.dto.AttendanceResponseDto;
import com.example.ems.dto.MonthlyAttendanceSummary;
import com.example.ems.entity.AttendanceStatus;
import com.example.ems.service.AttendanceService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    // CREATE
    @PostMapping
    public ResponseEntity<AttendanceResponseDto> addAttendance(
            @Valid @RequestBody AttendanceRequestDto request) {

        AttendanceResponseDto saved = attendanceService.addAttendance(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // READ ALL
    @GetMapping
    public ResponseEntity<List<AttendanceResponseDto>> getAllAttendance() {
        return ResponseEntity.ok(attendanceService.getAllAttendance());
    }

    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<AttendanceResponseDto>> getAttendanceByEmployee(
            @PathVariable Long employeeId) {

        return ResponseEntity.ok(attendanceService.getAttendanceByEmployee(employeeId));
    }

    @GetMapping("/date/{attendanceDate}")
    public ResponseEntity<List<AttendanceResponseDto>> getAttendanceByDate(
            @PathVariable LocalDate attendanceDate) {

        return ResponseEntity.ok(attendanceService.getAttendanceByDate(attendanceDate));
    }

    @GetMapping("/between")
    public ResponseEntity<List<AttendanceResponseDto>> getAttendanceBetweenDates(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {

        return ResponseEntity.ok(attendanceService.getAttendanceBetweenDates(startDate, endDate));
    }

    @GetMapping("/monthly/{employeeId}")
    public ResponseEntity<List<AttendanceResponseDto>> getMonthlyAttendance(
            @PathVariable Long employeeId,
            @RequestParam int year,
            @RequestParam int month) {

        return ResponseEntity.ok(attendanceService.getMonthlyAttendance(employeeId, year, month));
    }

    @GetMapping("/count/{employeeId}")
    public ResponseEntity<Long> countAttendanceByStatus(
            @PathVariable Long employeeId,
            @RequestParam AttendanceStatus status) {

        return ResponseEntity.ok(attendanceService.countAttendanceByStatus(employeeId, status));
    }

    @GetMapping("/monthly-summary/{employeeId}")
    public ResponseEntity<MonthlyAttendanceSummary> getMonthlyAttendanceSummary(
            @PathVariable Long employeeId,
            @RequestParam int year,
            @RequestParam int month) {

        return ResponseEntity.ok(attendanceService.getMonthlyAttendanceSummary(employeeId, year, month));
    }

    @GetMapping("/percentage/{employeeId}")
    public ResponseEntity<AttendancePercentageResponse> getAttendancePercentage(
            @PathVariable Long employeeId,
            @RequestParam int year,
            @RequestParam int month) {

        return ResponseEntity.ok(attendanceService.getAttendancePercentage(employeeId, year, month));
    }

    // READ BY ID
    @GetMapping("/{id}")
    public ResponseEntity<AttendanceResponseDto> getAttendanceById(@PathVariable Long id) {
        return ResponseEntity.ok(attendanceService.getAttendanceById(id));
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<AttendanceResponseDto> updateAttendance(
            @PathVariable Long id,
            @Valid @RequestBody AttendanceRequestDto request) {

        return ResponseEntity.ok(attendanceService.updateAttendance(id, request));
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAttendance(@PathVariable Long id) {
        attendanceService.deleteAttendance(id);
        return ResponseEntity.noContent().build();
    }
}
