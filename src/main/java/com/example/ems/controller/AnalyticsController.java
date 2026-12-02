package com.example.ems.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.ems.dto.DepartmentEmployeeCountDto;
import com.example.ems.dto.LeaveAnalyticsDto;
import com.example.ems.dto.MonthlyAttendanceAnalyticsDto;
import com.example.ems.dto.MonthlyPayrollAnalyticsDto;
import com.example.ems.service.AnalyticsService;

@RestController
@RequestMapping("/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(
            AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/attendance/monthly")
    public ResponseEntity<List<MonthlyAttendanceAnalyticsDto>>
    getMonthlyAttendanceAnalytics(
            @RequestParam int year) {

        return ResponseEntity.ok(
                analyticsService
                        .getMonthlyAttendanceAnalytics(year)
        );
    }

    @GetMapping("/departments/employees")
    public ResponseEntity<List<DepartmentEmployeeCountDto>>
    getDepartmentEmployeeCounts() {

        return ResponseEntity.ok(
                analyticsService
                        .getDepartmentEmployeeCounts()
        );
    }

    @GetMapping("/leaves")
    public ResponseEntity<List<LeaveAnalyticsDto>>
    getLeaveAnalytics() {

        return ResponseEntity.ok(
                analyticsService
                        .getLeaveAnalytics()
        );
    }
    
    @GetMapping("/payroll/monthly")
    public ResponseEntity<List<MonthlyPayrollAnalyticsDto>>
    getMonthlyPayrollAnalytics(
            @RequestParam int year) {

        return ResponseEntity.ok(
                analyticsService
                        .getMonthlyPayrollAnalytics(year)
        );
    }
}