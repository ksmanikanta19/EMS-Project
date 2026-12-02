package com.example.ems.service.impl;

import java.time.LocalDate;
import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.ems.dto.LeaveOverallStatisticsResponse;
import com.example.ems.dto.LeaveRequestDto;
import com.example.ems.dto.LeaveResponseDto;
import com.example.ems.dto.LeaveStatisticsResponse;
import com.example.ems.entity.Employee;
import com.example.ems.entity.Leave;
import com.example.ems.entity.LeaveStatus;
import com.example.ems.entity.Role;
import com.example.ems.entity.User;
import com.example.ems.exception.EmployeeNotFoundException;
import com.example.ems.exception.LeaveNotFoundException;
import com.example.ems.repository.EmployeeRepository;
import com.example.ems.repository.LeaveRepository;
import com.example.ems.repository.UserRepository;
import com.example.ems.service.LeaveService;
import com.example.ems.service.NotificationService;

@Service
@Transactional(readOnly = true)
public class LeaveServiceImpl implements LeaveService {

    private final LeaveRepository leaveRepository;
    private final EmployeeRepository employeeRepository;
    private final NotificationService notificationService;
    private final UserRepository userRepository;

    public LeaveServiceImpl(
            LeaveRepository leaveRepository,
            EmployeeRepository employeeRepository,
            NotificationService notificationService,
            UserRepository userRepository) {

        this.leaveRepository = leaveRepository;
        this.employeeRepository = employeeRepository;
        this.notificationService = notificationService;
        this.userRepository = userRepository;
    }

    // APPLY LEAVE
    @Override
    @Transactional
    public LeaveResponseDto applyLeave(LeaveRequestDto request) {
        validateRequest(request);
        checkEmployeeAccess(request.getEmployeeId());

        Employee employee = employeeRepository.findById(request.getEmployeeId())
                .orElseThrow(() -> new EmployeeNotFoundException(
                        "Employee not found with id: " + request.getEmployeeId()));

        validateDates(request.getStartDate(), request.getEndDate());

        List<Leave> overlappingLeaves = leaveRepository
                .findByEmployeeIdAndStatusInAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                        request.getEmployeeId(),
                        List.of(LeaveStatus.PENDING, LeaveStatus.APPROVED),
                        request.getEndDate(),
                        request.getStartDate());

        if (!overlappingLeaves.isEmpty()) {
            throw new IllegalArgumentException(
                    "Employee already has a pending or approved leave during the requested dates");
        }

        Leave leave = new Leave();
        leave.setEmployee(employee);
        leave.setLeaveType(request.getLeaveType());
        leave.setStartDate(request.getStartDate());
        leave.setEndDate(request.getEndDate());
        leave.setReason(request.getReason());

        // These values are controlled by the backend.
        leave.setStatus(LeaveStatus.PENDING);
        leave.setAppliedDate(LocalDate.now());

        Leave savedLeave = leaveRepository.save(leave);

        // Notify ADMIN and HR
        List<User> adminsAndHr = userRepository.findByRoleIn(List.of(Role.ADMIN, Role.HR));
        String employeeName = employee.getFullName();

        for (User user : adminsAndHr) {
            notificationService.createNotification(
                    user,
                    employeeName + " has submitted a new leave request.");
        }

        return convertToDto(savedLeave);
    }

    // GET ALL LEAVES
    @Override
    public List<LeaveResponseDto> getAllLeaves() {
        if (hasHrOrAdminAccess()) {
            return leaveRepository.findAll()
                    .stream()
                    .map(this::convertToDto)
                    .toList();
        }

        Employee loggedInEmployee = getLoggedInEmployee();
        return leaveRepository.findByEmployeeId(loggedInEmployee.getId())
                .stream()
                .map(this::convertToDto)
                .toList();
    }

    // GET LEAVE BY ID
    @Override
    public LeaveResponseDto getLeaveById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Leave ID is required");
        }
        Leave leave = leaveRepository.findById(id)
                .orElseThrow(() -> new LeaveNotFoundException("Leave not found with id: " + id));

        checkEmployeeAccess(leave.getEmployee().getId());
        return convertToDto(leave);
    }

    // GET LEAVES BY EMPLOYEE
    @Override
    public List<LeaveResponseDto> getLeavesByEmployee(Long employeeId) {
        if (employeeId == null) {
            throw new IllegalArgumentException("Employee ID is required");
        }
        checkEmployeeAccess(employeeId);

        if (!employeeRepository.existsById(employeeId)) {
            throw new EmployeeNotFoundException("Employee not found with id: " + employeeId);
        }

        return leaveRepository.findByEmployeeId(employeeId)
                .stream()
                .map(this::convertToDto)
                .toList();
    }

    // GET LEAVES BY STATUS
    @Override
    public List<LeaveResponseDto> getLeavesByStatus(LeaveStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Leave status is required");
        }

        if (hasHrOrAdminAccess()) {
            return leaveRepository.findByStatus(status)
                    .stream()
                    .map(this::convertToDto)
                    .toList();
        }

        Employee loggedInEmployee = getLoggedInEmployee();
        return leaveRepository.findByEmployeeIdAndStatus(loggedInEmployee.getId(), status)
                .stream()
                .map(this::convertToDto)
                .toList();
    }

    // GET LEAVES BY EMPLOYEE AND STATUS
    @Override
    public List<LeaveResponseDto> getLeavesByEmployeeAndStatus(Long employeeId, LeaveStatus status) {
        if (employeeId == null) {
            throw new IllegalArgumentException("Employee ID is required");
        }
        if (status == null) {
            throw new IllegalArgumentException("Leave status is required");
        }
        checkEmployeeAccess(employeeId);

        if (!employeeRepository.existsById(employeeId)) {
            throw new EmployeeNotFoundException("Employee not found with id: " + employeeId);
        }

        return leaveRepository.findByEmployeeIdAndStatus(employeeId, status)
                .stream()
                .map(this::convertToDto)
                .toList();
    }

    // GET LEAVES BETWEEN DATES
    @Override
    public List<LeaveResponseDto> getLeavesBetweenDates(LocalDate startDate, LocalDate endDate) {
        validateDates(startDate, endDate);

        if (hasHrOrAdminAccess()) {
            return leaveRepository
                    .findByStartDateLessThanEqualAndEndDateGreaterThanEqual(endDate, startDate)
                    .stream()
                    .map(this::convertToDto)
                    .toList();
        }

        Employee loggedInEmployee = getLoggedInEmployee();
        return leaveRepository
                .findByEmployeeIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                        loggedInEmployee.getId(), endDate, startDate)
                .stream()
                .map(this::convertToDto)
                .toList();
    }

    // UPDATE LEAVE
    @Override
    @Transactional
    public LeaveResponseDto updateLeave(Long id, LeaveRequestDto request) {
        if (id == null) {
            throw new IllegalArgumentException("Leave ID is required");
        }
        validateRequest(request);

        Leave existing = leaveRepository.findById(id)
                .orElseThrow(() -> new LeaveNotFoundException("Leave not found with id: " + id));

        // The employee can update only their own leave.
        checkEmployeeAccess(existing.getEmployee().getId());

        if (existing.getStatus() != LeaveStatus.PENDING) {
            throw new IllegalArgumentException("Only pending leaves can be updated");
        }

        checkEmployeeAccess(request.getEmployeeId());

        Employee employee = employeeRepository.findById(request.getEmployeeId())
                .orElseThrow(() -> new EmployeeNotFoundException(
                        "Employee not found with id: " + request.getEmployeeId()));

        validateDates(request.getStartDate(), request.getEndDate());

        List<Leave> overlappingLeaves = leaveRepository
                .findByEmployeeIdAndStatusInAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                        request.getEmployeeId(),
                        List.of(LeaveStatus.PENDING, LeaveStatus.APPROVED),
                        request.getEndDate(),
                        request.getStartDate());

        for (Leave leave : overlappingLeaves) {
            if (!leave.getId().equals(id)) {
                throw new IllegalArgumentException(
                        "Employee already has a pending or approved leave during the requested dates");
            }
        }

        existing.setEmployee(employee);
        existing.setLeaveType(request.getLeaveType());
        existing.setStartDate(request.getStartDate());
        existing.setEndDate(request.getEndDate());
        existing.setReason(request.getReason());

        Leave updatedLeave = leaveRepository.save(existing);
        return convertToDto(updatedLeave);
    }

    // APPROVE LEAVE
    @Override
    @Transactional
    public void approveLeave(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Leave ID is required");
        }
        checkHrOrAdminAccess();

        Leave leave = leaveRepository.findById(id)
                .orElseThrow(() -> new LeaveNotFoundException("Leave not found with id: " + id));

        if (leave.getStatus() != LeaveStatus.PENDING) {
            throw new IllegalArgumentException("Only pending leaves can be approved");
        }

        leave.setStatus(LeaveStatus.APPROVED);
        leaveRepository.save(leave);

        if (leave.getEmployee() != null && leave.getEmployee().getUser() != null) {
            notificationService.createNotification(
                    leave.getEmployee().getUser(),
                    "Your leave request has been approved.");
        }
    }

    // REJECT LEAVE
    @Override
    @Transactional
    public void rejectLeave(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Leave ID is required");
        }
        checkHrOrAdminAccess();

        Leave leave = leaveRepository.findById(id)
                .orElseThrow(() -> new LeaveNotFoundException("Leave not found with id: " + id));

        if (leave.getStatus() != LeaveStatus.PENDING) {
            throw new IllegalArgumentException("Only pending leaves can be rejected");
        }

        leave.setStatus(LeaveStatus.REJECTED);
        leaveRepository.save(leave);

        if (leave.getEmployee() != null && leave.getEmployee().getUser() != null) {
            notificationService.createNotification(
                    leave.getEmployee().getUser(),
                    "Your leave request has been rejected.");
        }
    }

    // DELETE LEAVE
    @Override
    @Transactional
    public void deleteLeave(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Leave ID is required");
        }
        Leave leave = leaveRepository.findById(id)
                .orElseThrow(() -> new LeaveNotFoundException("Leave not found with id: " + id));

        checkEmployeeAccess(leave.getEmployee().getId());

        if (leave.getStatus() != LeaveStatus.PENDING) {
            throw new IllegalArgumentException("Only pending leaves can be deleted");
        }

        leaveRepository.delete(leave);
    }

    // VALIDATE REQUEST
    private void validateRequest(LeaveRequestDto request) {
        if (request == null) {
            throw new IllegalArgumentException("Leave request cannot be null");
        }
        if (request.getEmployeeId() == null) {
            throw new IllegalArgumentException("Employee ID is required");
        }
        if (request.getLeaveType() == null) {
            throw new IllegalArgumentException("Leave type is required");
        }
        if (request.getStartDate() == null || request.getEndDate() == null) {
            throw new IllegalArgumentException("Leave start date and end date are required");
        }
    }

    // VALIDATE DATES
    private void validateDates(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Start date and end date are required");
        }
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("End date cannot be before start date");
        }
    }

    // CONVERT ENTITY TO DTO
    private LeaveResponseDto convertToDto(Leave leave) {
        if (leave == null) {
            return null;
        }
        Employee employee = leave.getEmployee();
        Long employeeId = employee != null ? employee.getId() : null;
        String employeeCode = employee != null ? employee.getEmployeeCode() : null;
        String employeeName = employee != null ? employee.getFullName() : null;

        return new LeaveResponseDto(
                leave.getId(),
                employeeId,
                employeeCode,
                employeeName,
                leave.getLeaveType(),
                leave.getStartDate(),
                leave.getEndDate(),
                leave.getReason(),
                leave.getStatus(),
                leave.getAppliedDate());
    }

    // GET EMPLOYEE LEAVE STATISTICS
    @Override
    public LeaveStatisticsResponse getLeaveStatistics(Long employeeId) {
        if (employeeId == null) {
            throw new IllegalArgumentException("Employee ID is required");
        }
        checkEmployeeAccess(employeeId);

        employeeRepository.findById(employeeId)
                .orElseThrow(() -> new EmployeeNotFoundException(
                        "Employee not found with id: " + employeeId));

        long totalLeaves = leaveRepository.countByEmployeeId(employeeId);
        long pendingLeaves = leaveRepository.countByEmployeeIdAndStatus(employeeId, LeaveStatus.PENDING);
        long approvedLeaves = leaveRepository.countByEmployeeIdAndStatus(employeeId, LeaveStatus.APPROVED);
        long rejectedLeaves = leaveRepository.countByEmployeeIdAndStatus(employeeId, LeaveStatus.REJECTED);

        return new LeaveStatisticsResponse(
                employeeId,
                totalLeaves,
                pendingLeaves,
                approvedLeaves,
                rejectedLeaves);
    }

    // GET LOGGED-IN USERNAME
    private String getLoggedInUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication.getName() == null
                || "anonymousUser".equals(authentication.getName())) {

            throw new AccessDeniedException("User is not authenticated");
        }

        return authentication.getName();
    }

    // GET LOGGED-IN EMPLOYEE
    private Employee getLoggedInEmployee() {
        String username = getLoggedInUsername();

        return employeeRepository.findByUserUsername(username)
                .orElseThrow(() -> new EmployeeNotFoundException(
                        "Employee profile not found for user: " + username));
    }

    // CHECK EMPLOYEE ACCESS
    private void checkEmployeeAccess(Long employeeId) {
        if (employeeId == null) {
            throw new IllegalArgumentException("Employee ID is required");
        }

        if (hasHrOrAdminAccess()) {
            return;
        }

        Employee loggedInEmployee = getLoggedInEmployee();

        if (!loggedInEmployee.getId().equals(employeeId)) {
            throw new AccessDeniedException("You are not allowed to access another employee's leave records");
        }
    }

    // CHECK ADMIN OR HR ACCESS
    private void checkHrOrAdminAccess() {
        if (!hasHrOrAdminAccess()) {
            throw new AccessDeniedException("Only ADMIN or HR can approve or reject leaves");
        }
    }

    // CHECK WHETHER USER HAS ADMIN OR HR ROLE
    private boolean hasHrOrAdminAccess() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        return authentication.getAuthorities()
                .stream()
                .map(authority -> authority.getAuthority())
                .anyMatch(role ->
                        "ROLE_ADMIN".equals(role)
                        || "ROLE_HR".equals(role)
                        || "ADMIN".equals(role)
                        || "HR".equals(role));
    }

    // GET OVERALL LEAVE STATISTICS
    @Override
    public LeaveOverallStatisticsResponse getOverallLeaveStatistics() {
        checkHrOrAdminAccess();

        long totalLeaves = leaveRepository.count();
        long pendingLeaves = leaveRepository.countByStatus(LeaveStatus.PENDING);
        long approvedLeaves = leaveRepository.countByStatus(LeaveStatus.APPROVED);
        long rejectedLeaves = leaveRepository.countByStatus(LeaveStatus.REJECTED);

        return new LeaveOverallStatisticsResponse(
                totalLeaves,
                pendingLeaves,
                approvedLeaves,
                rejectedLeaves);
    }
}
