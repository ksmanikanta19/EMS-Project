package com.example.ems.service.impl;

import java.time.LocalDate;
import java.util.Optional;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.ems.dto.DashboardResponseDto;
import com.example.ems.entity.AttendanceStatus;
import com.example.ems.entity.Employee;
import com.example.ems.entity.LeaveStatus;
import com.example.ems.repository.AttendanceRepository;
import com.example.ems.repository.DepartmentRepository;
import com.example.ems.repository.EmployeeRepository;
import com.example.ems.repository.LeaveRepository;
import com.example.ems.repository.SalaryRepository;
import com.example.ems.service.DashboardService;

@Service
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final AttendanceRepository attendanceRepository;
    private final LeaveRepository leaveRepository;
    private final SalaryRepository salaryRepository;

    public DashboardServiceImpl(
            EmployeeRepository employeeRepository,
            DepartmentRepository departmentRepository,
            AttendanceRepository attendanceRepository,
            LeaveRepository leaveRepository,
            SalaryRepository salaryRepository) {

        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
        this.attendanceRepository = attendanceRepository;
        this.leaveRepository = leaveRepository;
        this.salaryRepository = salaryRepository;
    }

    @Override
    public DashboardResponseDto getDashboard() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("User is not authenticated");
        }

        boolean isAdminOrHr = authentication.getAuthorities().stream()
                .anyMatch(authority -> {
                    String role = authority.getAuthority();
                    return "ROLE_ADMIN".equals(role)
                            || "ROLE_HR".equals(role)
                            || "ADMIN".equals(role)
                            || "HR".equals(role);
                });

        if (isAdminOrHr) {
            return getAdminHrDashboard();
        }

        return getEmployeeDashboard(authentication.getName());
    }

    private DashboardResponseDto getAdminHrDashboard() {
        long totalEmployees = employeeRepository.count();
        long totalDepartments = departmentRepository.count();

        LocalDate today = LocalDate.now();

        long todayPresent = attendanceRepository
                .countByAttendanceDateAndStatus(today, AttendanceStatus.PRESENT);

        long todayAbsent = attendanceRepository
                .countByAttendanceDateAndStatus(today, AttendanceStatus.ABSENT);

        long todayLate = attendanceRepository
                .countByAttendanceDateAndStatus(today, AttendanceStatus.LATE);

        long todayHalfDay = attendanceRepository
                .countByAttendanceDateAndStatus(today, AttendanceStatus.HALF_DAY);

        long pendingLeaves = leaveRepository.countByStatus(LeaveStatus.PENDING);
        long approvedLeaves = leaveRepository.countByStatus(LeaveStatus.APPROVED);
        long rejectedLeaves = leaveRepository.countByStatus(LeaveStatus.REJECTED);

        long totalSalaryRecords = salaryRepository.count();
        long pendingSalaryPayments = salaryRepository.countByPaymentStatus("PENDING");
        long paidSalaryPayments = salaryRepository.countByPaymentStatus("PAID");

        return new DashboardResponseDto(
                totalEmployees,
                totalDepartments,
                todayPresent,
                todayAbsent,
                todayLate,
                todayHalfDay,
                pendingLeaves,
                approvedLeaves,
                rejectedLeaves,
                totalSalaryRecords,
                pendingSalaryPayments,
                paidSalaryPayments
        );
    }

    private DashboardResponseDto getEmployeeDashboard(String username) {
        Optional<Employee> employeeOpt = employeeRepository.findByUserUsername(username);

        if (employeeOpt.isEmpty()) {
            // New user without employee record linked yet: return clean default dashboard
            return new DashboardResponseDto(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0);
        }

        Employee employee = employeeOpt.get();
        long employeeId = employee.getId();

        long totalEmployees = 0;
        long totalDepartments = 0;

        LocalDate today = LocalDate.now();

        long todayPresent = attendanceRepository
                .findByEmployeeIdAndAttendanceDateBetween(employeeId, today, today)
                .stream()
                .filter(attendance -> attendance.getStatus() == AttendanceStatus.PRESENT)
                .count();

        long todayAbsent = attendanceRepository
                .findByEmployeeIdAndAttendanceDateBetween(employeeId, today, today)
                .stream()
                .filter(attendance -> attendance.getStatus() == AttendanceStatus.ABSENT)
                .count();

        long todayLate = attendanceRepository
                .findByEmployeeIdAndAttendanceDateBetween(employeeId, today, today)
                .stream()
                .filter(attendance -> attendance.getStatus() == AttendanceStatus.LATE)
                .count();

        long todayHalfDay = attendanceRepository
                .findByEmployeeIdAndAttendanceDateBetween(employeeId, today, today)
                .stream()
                .filter(attendance -> attendance.getStatus() == AttendanceStatus.HALF_DAY)
                .count();

        long pendingLeaves = leaveRepository.countByEmployeeIdAndStatus(employeeId, LeaveStatus.PENDING);
        long approvedLeaves = leaveRepository.countByEmployeeIdAndStatus(employeeId, LeaveStatus.APPROVED);
        long rejectedLeaves = leaveRepository.countByEmployeeIdAndStatus(employeeId, LeaveStatus.REJECTED);

        long totalSalaryRecords = salaryRepository.findByEmployeeId(employeeId).size();

        long pendingSalaryPayments = salaryRepository.findByEmployeeId(employeeId)
                .stream()
                .filter(salary -> "PENDING".equalsIgnoreCase(salary.getPaymentStatus()))
                .count();

        long paidSalaryPayments = salaryRepository.findByEmployeeId(employeeId)
                .stream()
                .filter(salary -> "PAID".equalsIgnoreCase(salary.getPaymentStatus()))
                .count();

        return new DashboardResponseDto(
                totalEmployees,
                totalDepartments,
                todayPresent,
                todayAbsent,
                todayLate,
                todayHalfDay,
                pendingLeaves,
                approvedLeaves,
                rejectedLeaves,
                totalSalaryRecords,
                pendingSalaryPayments,
                paidSalaryPayments
        );
    }
}
