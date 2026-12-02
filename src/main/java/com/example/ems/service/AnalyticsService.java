package com.example.ems.service;

import java.util.List;

import com.example.ems.dto.DepartmentEmployeeCountDto;
import com.example.ems.dto.LeaveAnalyticsDto;
import com.example.ems.dto.MonthlyAttendanceAnalyticsDto;
import com.example.ems.dto.MonthlyPayrollAnalyticsDto;

public interface AnalyticsService {

    List<MonthlyAttendanceAnalyticsDto>
    getMonthlyAttendanceAnalytics(int year);

    List<DepartmentEmployeeCountDto>
    getDepartmentEmployeeCounts();

    List<LeaveAnalyticsDto>
    getLeaveAnalytics();

    List<MonthlyPayrollAnalyticsDto>
    getMonthlyPayrollAnalytics(int year);
}