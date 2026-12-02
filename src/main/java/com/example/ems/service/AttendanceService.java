package com.example.ems.service;

import java.time.LocalDate;
import java.util.List;

import com.example.ems.dto.AttendancePercentageResponse;
import com.example.ems.dto.AttendanceRequestDto;
import com.example.ems.dto.AttendanceResponseDto;
import com.example.ems.dto.MonthlyAttendanceSummary;
import com.example.ems.entity.AttendanceStatus;

public interface AttendanceService {

    AttendanceResponseDto addAttendance(AttendanceRequestDto request);

    List<AttendanceResponseDto> getAllAttendance();

    AttendanceResponseDto getAttendanceById(Long id);

    AttendanceResponseDto updateAttendance(Long id, AttendanceRequestDto request);

    void deleteAttendance(Long id);

    List<AttendanceResponseDto> getAttendanceByEmployee(Long employeeId);

    List<AttendanceResponseDto> getAttendanceByDate(LocalDate attendanceDate);

    List<AttendanceResponseDto> getAttendanceBetweenDates(LocalDate startDate, LocalDate endDate);

    List<AttendanceResponseDto> getMonthlyAttendance(Long employeeId, int year, int month);

    long countAttendanceByStatus(Long employeeId, AttendanceStatus status);

    long getMonthlyStatusCount(Long employeeId, LocalDate startDate, LocalDate endDate, AttendanceStatus status);

    MonthlyAttendanceSummary getMonthlyAttendanceSummary(Long employeeId, int year, int month);

    long getTotalAttendanceBetweenDates(Long employeeId, LocalDate startDate, LocalDate endDate);

    AttendancePercentageResponse getAttendancePercentage(Long employeeId, int year, int month);
}
