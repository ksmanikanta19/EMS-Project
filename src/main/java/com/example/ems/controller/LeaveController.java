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

import com.example.ems.dto.ApiResponse;
import com.example.ems.dto.LeaveOverallStatisticsResponse;
import com.example.ems.dto.LeaveRequestDto;
import com.example.ems.dto.LeaveResponseDto;
import com.example.ems.dto.LeaveStatisticsResponse;
import com.example.ems.entity.LeaveStatus;
import com.example.ems.service.LeaveService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/leaves")
public class LeaveController {

    private final LeaveService leaveService;

    public LeaveController(LeaveService leaveService) {
        this.leaveService = leaveService;
    }

    // Apply for leave
    @PostMapping
    public ResponseEntity<LeaveResponseDto> applyLeave(
            @Valid @RequestBody LeaveRequestDto request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(leaveService.applyLeave(request));
    }

    // Get all leaves
    @GetMapping
    public ResponseEntity<List<LeaveResponseDto>> getAllLeaves() {
        return ResponseEntity.ok(leaveService.getAllLeaves());
    }

    // Get leave by ID
    @GetMapping("/{id}")
    public ResponseEntity<LeaveResponseDto> getLeaveById(@PathVariable Long id) {
        return ResponseEntity.ok(leaveService.getLeaveById(id));
    }

    // Get leaves by employee
    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<LeaveResponseDto>> getLeavesByEmployee(
            @PathVariable Long employeeId) {

        return ResponseEntity.ok(leaveService.getLeavesByEmployee(employeeId));
    }

    // Get leaves by status
    @GetMapping("/status/{status}")
    public ResponseEntity<List<LeaveResponseDto>> getLeavesByStatus(
            @PathVariable LeaveStatus status) {

        return ResponseEntity.ok(leaveService.getLeavesByStatus(status));
    }

    // Get employee leaves by status
    @GetMapping("/employee/{employeeId}/status/{status}")
    public ResponseEntity<List<LeaveResponseDto>> getLeavesByEmployeeAndStatus(
            @PathVariable Long employeeId,
            @PathVariable LeaveStatus status) {

        return ResponseEntity.ok(leaveService.getLeavesByEmployeeAndStatus(employeeId, status));
    }

    // Get leaves between dates
    @GetMapping("/between")
    public ResponseEntity<List<LeaveResponseDto>> getLeavesBetweenDates(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {

        return ResponseEntity.ok(leaveService.getLeavesBetweenDates(startDate, endDate));
    }

    // Update leave
    @PutMapping("/{id}")
    public ResponseEntity<LeaveResponseDto> updateLeave(
            @PathVariable Long id,
            @Valid @RequestBody LeaveRequestDto request) {

        return ResponseEntity.ok(leaveService.updateLeave(id, request));
    }

    // Approve leave
    @PutMapping("/{id}/approve")
    public ResponseEntity<ApiResponse<Void>> approveLeave(@PathVariable Long id) {
        leaveService.approveLeave(id);
        return ResponseEntity.ok(ApiResponse.ok("Leave approved successfully"));
    }

    // Reject leave
    @PutMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<Void>> rejectLeave(@PathVariable Long id) {
        leaveService.rejectLeave(id);
        return ResponseEntity.ok(ApiResponse.ok("Leave rejected successfully"));
    }

    // Delete leave
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLeave(@PathVariable Long id) {
        leaveService.deleteLeave(id);
        return ResponseEntity.noContent().build();
    }

    // Get employee leave statistics
    @GetMapping("/employee/{employeeId}/statistics")
    public ResponseEntity<LeaveStatisticsResponse> getLeaveStatistics(
            @PathVariable Long employeeId) {

        return ResponseEntity.ok(leaveService.getLeaveStatistics(employeeId));
    }

    // Get overall leave statistics (ADMIN / HR)
    @GetMapping("/statistics")
    public ResponseEntity<LeaveOverallStatisticsResponse> getOverallLeaveStatistics() {
        return ResponseEntity.ok(leaveService.getOverallLeaveStatistics());
    }
}
