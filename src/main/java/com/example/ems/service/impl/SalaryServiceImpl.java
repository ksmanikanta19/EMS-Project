package com.example.ems.service.impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.ems.dto.SalaryRequestDto;
import com.example.ems.dto.SalaryResponseDto;
import com.example.ems.entity.Employee;
import com.example.ems.entity.Salary;
import com.example.ems.exception.EmployeeNotFoundException;
import com.example.ems.repository.EmployeeRepository;
import com.example.ems.repository.SalaryRepository;
import com.example.ems.service.SalaryService;

import jakarta.persistence.EntityNotFoundException;

@Service
@Transactional(readOnly = true)
public class SalaryServiceImpl implements SalaryService {

    private final SalaryRepository salaryRepository;
    private final EmployeeRepository employeeRepository;

    public SalaryServiceImpl(
            SalaryRepository salaryRepository,
            EmployeeRepository employeeRepository) {

        this.salaryRepository = salaryRepository;
        this.employeeRepository = employeeRepository;
    }

    // Add salary
    @Override
    @Transactional
    public SalaryResponseDto addSalary(SalaryRequestDto request) {
        checkHrOrAdminAccess();
        validateSalaryRequest(request);

        Employee employee = employeeRepository.findById(request.getEmployeeId())
                .orElseThrow(() -> new EmployeeNotFoundException(
                        "Employee not found with id: " + request.getEmployeeId()));

        boolean alreadyExists = salaryRepository.existsByEmployeeIdAndSalaryMonth(
                request.getEmployeeId(),
                request.getSalaryMonth());

        if (alreadyExists) {
            throw new IllegalArgumentException(
                    "Salary already exists for employee ID " + request.getEmployeeId()
                            + " and month " + request.getSalaryMonth());
        }

        BigDecimal allowances = getAmountOrZero(request.getAllowances());
        BigDecimal deductions = getAmountOrZero(request.getDeductions());

        BigDecimal netSalary = calculateNetSalary(
                request.getBasicSalary(),
                allowances,
                deductions);

        Salary salary = new Salary();
        salary.setEmployee(employee);
        salary.setSalaryMonth(request.getSalaryMonth());
        salary.setBasicSalary(request.getBasicSalary());
        salary.setAllowances(allowances);
        salary.setDeductions(deductions);
        salary.setNetSalary(netSalary);
        salary.setPaymentStatus("PENDING");

        Salary savedSalary = salaryRepository.save(salary);
        return convertToDto(savedSalary);
    }

    // Get all salaries
    @Override
    public List<SalaryResponseDto> getAllSalaries() {
        if (hasHrOrAdminAccess()) {
            return salaryRepository.findAll()
                    .stream()
                    .map(this::convertToDto)
                    .toList();
        }

        Employee loggedInEmployee = getLoggedInEmployee();
        return salaryRepository.findByEmployeeId(loggedInEmployee.getId())
                .stream()
                .map(this::convertToDto)
                .toList();
    }

    // Get salary by ID
    @Override
    public SalaryResponseDto getSalaryById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Salary ID is required");
        }
        Salary salary = salaryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Salary not found with id: " + id));

        if (salary.getEmployee() != null) {
            checkEmployeeAccess(salary.getEmployee().getId());
        }

        return convertToDto(salary);
    }

    // Get salaries by employee
    @Override
    public List<SalaryResponseDto> getSalariesByEmployee(Long employeeId) {
        if (employeeId == null) {
            throw new IllegalArgumentException("Employee ID is required");
        }
        checkEmployeeAccess(employeeId);

        if (!employeeRepository.existsById(employeeId)) {
            throw new EmployeeNotFoundException("Employee not found with id: " + employeeId);
        }

        return salaryRepository.findByEmployeeId(employeeId)
                .stream()
                .map(this::convertToDto)
                .toList();
    }

    // Get employee salary for a particular month
    @Override
    public SalaryResponseDto getEmployeeSalaryForMonth(Long employeeId, LocalDate salaryMonth) {
        if (employeeId == null) {
            throw new IllegalArgumentException("Employee ID is required");
        }
        if (salaryMonth == null) {
            throw new IllegalArgumentException("Salary month is required");
        }
        checkEmployeeAccess(employeeId);

        Salary salary = salaryRepository
                .findByEmployeeIdAndSalaryMonth(employeeId, salaryMonth)
                .stream()
                .findFirst()
                .orElseThrow(() -> new EntityNotFoundException(
                        "Salary not found for employee ID " + employeeId + " and month " + salaryMonth));

        return convertToDto(salary);
    }

    // Get salaries by month
    @Override
    public List<SalaryResponseDto> getSalariesByMonth(LocalDate salaryMonth) {
        if (salaryMonth == null) {
            throw new IllegalArgumentException("Salary month is required");
        }

        if (hasHrOrAdminAccess()) {
            return salaryRepository.findBySalaryMonth(salaryMonth)
                    .stream()
                    .map(this::convertToDto)
                    .toList();
        }

        Employee loggedInEmployee = getLoggedInEmployee();
        return salaryRepository.findByEmployeeIdAndSalaryMonth(loggedInEmployee.getId(), salaryMonth)
                .stream()
                .map(this::convertToDto)
                .toList();
    }

    // Get salaries by payment status
    @Override
    public List<SalaryResponseDto> getSalariesByPaymentStatus(String paymentStatus) {
        if (paymentStatus == null || paymentStatus.isBlank()) {
            throw new IllegalArgumentException("Payment status is required");
        }

        if (hasHrOrAdminAccess()) {
            return salaryRepository.findByPaymentStatus(paymentStatus.trim())
                    .stream()
                    .map(this::convertToDto)
                    .toList();
        }

        Employee loggedInEmployee = getLoggedInEmployee();
        return salaryRepository.findByEmployeeId(loggedInEmployee.getId())
                .stream()
                .filter(salary -> salary.getPaymentStatus() != null
                        && salary.getPaymentStatus().equalsIgnoreCase(paymentStatus.trim()))
                .map(this::convertToDto)
                .toList();
    }

    // Update salary
    @Override
    @Transactional
    public SalaryResponseDto updateSalary(Long id, SalaryRequestDto request) {
        if (id == null) {
            throw new IllegalArgumentException("Salary ID is required");
        }
        checkHrOrAdminAccess();
        validateSalaryRequest(request);

        Salary existingSalary = salaryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Salary not found with id: " + id));

        // Prevent editing an already paid salary
        if ("PAID".equalsIgnoreCase(existingSalary.getPaymentStatus())) {
            throw new IllegalStateException("Paid salary cannot be modified");
        }

        Employee employee = employeeRepository.findById(request.getEmployeeId())
                .orElseThrow(() -> new EmployeeNotFoundException(
                        "Employee not found with id: " + request.getEmployeeId()));

        boolean sameEmployee = existingSalary.getEmployee() != null
                && existingSalary.getEmployee().getId().equals(request.getEmployeeId());

        boolean sameMonth = existingSalary.getSalaryMonth() != null
                && existingSalary.getSalaryMonth().equals(request.getSalaryMonth());

        if (!sameEmployee || !sameMonth) {
            boolean alreadyExists = salaryRepository.existsByEmployeeIdAndSalaryMonth(
                    request.getEmployeeId(),
                    request.getSalaryMonth());

            if (alreadyExists) {
                throw new IllegalArgumentException(
                        "Salary already exists for employee ID " + request.getEmployeeId()
                                + " and month " + request.getSalaryMonth());
            }
        }

        BigDecimal allowances = getAmountOrZero(request.getAllowances());
        BigDecimal deductions = getAmountOrZero(request.getDeductions());

        BigDecimal netSalary = calculateNetSalary(
                request.getBasicSalary(),
                allowances,
                deductions);

        existingSalary.setEmployee(employee);
        existingSalary.setSalaryMonth(request.getSalaryMonth());
        existingSalary.setBasicSalary(request.getBasicSalary());
        existingSalary.setAllowances(allowances);
        existingSalary.setDeductions(deductions);
        existingSalary.setNetSalary(netSalary);

        Salary updatedSalary = salaryRepository.save(existingSalary);
        return convertToDto(updatedSalary);
    }

    // Mark salary as paid
    @Override
    @Transactional
    public void markSalaryAsPaid(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Salary ID is required");
        }
        checkHrOrAdminAccess();

        Salary salary = salaryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Salary not found with id: " + id));

        if ("PAID".equalsIgnoreCase(salary.getPaymentStatus())) {
            throw new IllegalStateException("Salary is already paid");
        }

        salary.setPaymentStatus("PAID");
        salaryRepository.save(salary);
    }

    // Delete salary
    @Override
    @Transactional
    public void deleteSalary(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Salary ID is required");
        }
        checkHrOrAdminAccess();

        Salary salary = salaryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Salary not found with id: " + id));

        salaryRepository.delete(salary);
    }

    // Convert Salary entity to DTO
    private SalaryResponseDto convertToDto(Salary salary) {
        if (salary == null) {
            return null;
        }

        Employee employee = salary.getEmployee();
        Long employeeId = employee != null ? employee.getId() : null;
        String employeeCode = employee != null ? employee.getEmployeeCode() : null;
        String employeeName = employee != null ? employee.getFullName() : null;

        return new SalaryResponseDto(
                salary.getId(),
                employeeId,
                employeeCode,
                employeeName,
                salary.getSalaryMonth(),
                salary.getBasicSalary(),
                salary.getAllowances(),
                salary.getDeductions(),
                salary.getNetSalary(),
                salary.getPaymentStatus()
        );
    }

    // Get logged-in username
    private String getLoggedInUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated() || authentication.getName() == null) {
            throw new AccessDeniedException("User is not authenticated");
        }

        return authentication.getName();
    }

    // Get logged-in employee
    private Employee getLoggedInEmployee() {
        String username = getLoggedInUsername();

        return employeeRepository.findByUserUsername(username)
                .orElseThrow(() -> new EmployeeNotFoundException(
                        "Employee profile not found for user: " + username));
    }

    // Check employee ownership
    private void checkEmployeeAccess(Long employeeId) {
        if (employeeId == null) {
            throw new IllegalArgumentException("Employee ID is required");
        }

        if (hasHrOrAdminAccess()) {
            return;
        }

        Employee loggedInEmployee = getLoggedInEmployee();

        if (!loggedInEmployee.getId().equals(employeeId)) {
            throw new AccessDeniedException("You are not allowed to access another employee's salary");
        }
    }

    // Check whether current user is ADMIN or HR
    private boolean hasHrOrAdminAccess() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN")
                        || authority.getAuthority().equals("ROLE_HR")
                        || authority.getAuthority().equals("ADMIN")
                        || authority.getAuthority().equals("HR"));
    }

    // Restrict write operations to ADMIN and HR
    private void checkHrOrAdminAccess() {
        if (!hasHrOrAdminAccess()) {
            throw new AccessDeniedException("Only ADMIN or HR can perform this operation");
        }
    }

    // Validate salary request
    private void validateSalaryRequest(SalaryRequestDto request) {
        if (request == null) {
            throw new IllegalArgumentException("Salary details are required");
        }

        if (request.getEmployeeId() == null) {
            throw new IllegalArgumentException("Employee ID is required");
        }

        if (request.getSalaryMonth() == null) {
            throw new IllegalArgumentException("Salary month is required");
        }

        if (request.getBasicSalary() == null
                || request.getBasicSalary().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Basic salary must be zero or greater");
        }

        if (request.getAllowances() != null
                && request.getAllowances().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Allowances cannot be negative");
        }

        if (request.getDeductions() != null
                && request.getDeductions().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Deductions cannot be negative");
        }
    }

    // Replace null amounts with zero
    private BigDecimal getAmountOrZero(BigDecimal amount) {
        return amount != null ? amount : BigDecimal.ZERO;
    }

    // Calculate net salary
    private BigDecimal calculateNetSalary(
            BigDecimal basicSalary,
            BigDecimal allowances,
            BigDecimal deductions) {

        BigDecimal basic = basicSalary != null ? basicSalary : BigDecimal.ZERO;
        BigDecimal netSalary = basic.add(allowances).subtract(deductions);

        if (netSalary.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Net salary cannot be negative");
        }

        return netSalary;
    }
}
