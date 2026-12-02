package com.example.ems.service.impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.ems.dto.DepartmentEmployeeCountDto;
import com.example.ems.dto.LeaveAnalyticsDto;
import com.example.ems.dto.MonthlyAttendanceAnalyticsDto;
import com.example.ems.dto.MonthlyPayrollAnalyticsDto;
import com.example.ems.entity.Attendance;
import com.example.ems.entity.AttendanceStatus;
import com.example.ems.entity.Department;
import com.example.ems.entity.LeaveStatus;
import com.example.ems.entity.LeaveType;
import com.example.ems.entity.Salary;
import com.example.ems.repository.AttendanceRepository;
import com.example.ems.repository.DepartmentRepository;
import com.example.ems.repository.EmployeeRepository;
import com.example.ems.repository.LeaveRepository;
import com.example.ems.repository.SalaryRepository;
import com.example.ems.service.AnalyticsService;

@Service
@Transactional(readOnly = true)
public class AnalyticsServiceImpl implements AnalyticsService {

    private final AttendanceRepository attendanceRepository;
    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;
    private final LeaveRepository leaveRepository;
    private final SalaryRepository salaryRepository;

    public AnalyticsServiceImpl(
            AttendanceRepository attendanceRepository,
            DepartmentRepository departmentRepository,
            EmployeeRepository employeeRepository,
            LeaveRepository leaveRepository,
            SalaryRepository salaryRepository) {

        this.attendanceRepository = attendanceRepository;
        this.departmentRepository = departmentRepository;
        this.employeeRepository = employeeRepository;
        this.leaveRepository = leaveRepository;
        this.salaryRepository = salaryRepository;
    }

    @Override
    public List<MonthlyAttendanceAnalyticsDto> getMonthlyAttendanceAnalytics(int year) {
        List<MonthlyAttendanceAnalyticsDto> result = new ArrayList<>();

        for (int month = 1; month <= 12; month++) {
            LocalDate startDate = LocalDate.of(year, month, 1);
            LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());

            List<Attendance> attendanceList = attendanceRepository.findByAttendanceDateBetween(startDate, endDate);

            long present = attendanceList.stream()
                    .filter(a -> a.getStatus() == AttendanceStatus.PRESENT)
                    .count();

            long absent = attendanceList.stream()
                    .filter(a -> a.getStatus() == AttendanceStatus.ABSENT)
                    .count();

            long late = attendanceList.stream()
                    .filter(a -> a.getStatus() == AttendanceStatus.LATE)
                    .count();

            long halfDay = attendanceList.stream()
                    .filter(a -> a.getStatus() == AttendanceStatus.HALF_DAY)
                    .count();

            String monthName = Month.of(month).getDisplayName(TextStyle.FULL, Locale.ENGLISH);

            MonthlyAttendanceAnalyticsDto dto = new MonthlyAttendanceAnalyticsDto(
                    month,
                    monthName,
                    present,
                    absent,
                    late,
                    halfDay
            );

            result.add(dto);
        }

        return result;
    }

    @Override
    public List<DepartmentEmployeeCountDto> getDepartmentEmployeeCounts() {
        List<DepartmentEmployeeCountDto> result = new ArrayList<>();
        List<Department> departments = departmentRepository.findAll();

        for (Department department : departments) {
            long employeeCount = employeeRepository.countByDepartmentId(department.getId());

            DepartmentEmployeeCountDto dto = new DepartmentEmployeeCountDto(
                    department.getId(),
                    department.getDepartmentName(),
                    employeeCount
            );

            result.add(dto);
        }

        return result;
    }

    @Override
    public List<LeaveAnalyticsDto> getLeaveAnalytics() {
        List<LeaveAnalyticsDto> result = new ArrayList<>();

        for (LeaveType leaveType : LeaveType.values()) {
            long count = leaveRepository.countByLeaveTypeAndStatus(leaveType, LeaveStatus.APPROVED);

            LeaveAnalyticsDto dto = new LeaveAnalyticsDto(
                    leaveType,
                    count
            );

            result.add(dto);
        }

        return result;
    }

    @Override
    public List<MonthlyPayrollAnalyticsDto> getMonthlyPayrollAnalytics(int year) {
        List<MonthlyPayrollAnalyticsDto> result = new ArrayList<>();

        for (int month = 1; month <= 12; month++) {
            LocalDate salaryMonth = LocalDate.of(year, month, 1);

            List<Salary> salaryList = salaryRepository.findBySalaryMonth(salaryMonth);

            BigDecimal totalPayroll = salaryList.stream()
                    .map(Salary::getNetSalary)
                    .filter(net -> net != null)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            String monthName = Month.of(month).getDisplayName(TextStyle.FULL, Locale.ENGLISH);

            MonthlyPayrollAnalyticsDto dto = new MonthlyPayrollAnalyticsDto(
                    month,
                    monthName,
                    totalPayroll
            );

            result.add(dto);
        }

        return result;
    }
}
