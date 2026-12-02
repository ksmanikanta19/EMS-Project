package com.example.ems.service;

import java.time.LocalDate;
import java.util.List;

import com.example.ems.dto.LeaveOverallStatisticsResponse;
import com.example.ems.dto.LeaveRequestDto;
import com.example.ems.dto.LeaveResponseDto;
import com.example.ems.dto.LeaveStatisticsResponse;
import com.example.ems.entity.LeaveStatus;

public interface LeaveService {

    LeaveResponseDto applyLeave(
            LeaveRequestDto request);

    List<LeaveResponseDto> getAllLeaves();

    LeaveResponseDto getLeaveById(Long id);

    List<LeaveResponseDto> getLeavesByEmployee(
            Long employeeId);

    List<LeaveResponseDto> getLeavesByStatus(
            LeaveStatus status);

    List<LeaveResponseDto> getLeavesByEmployeeAndStatus(
            Long employeeId,
            LeaveStatus status);

    List<LeaveResponseDto> getLeavesBetweenDates(
            LocalDate startDate,
            LocalDate endDate);

    LeaveResponseDto updateLeave(
            Long id,
            LeaveRequestDto request);

    void approveLeave(Long id);

    void rejectLeave(Long id);

    void deleteLeave(Long id);
    
    LeaveStatisticsResponse getLeaveStatistics(
            Long employeeId);
    
    LeaveOverallStatisticsResponse getOverallLeaveStatistics();
}