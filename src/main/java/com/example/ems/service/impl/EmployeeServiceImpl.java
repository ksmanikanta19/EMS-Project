package com.example.ems.service.impl;

import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.ems.entity.Employee;
import com.example.ems.entity.User;
import com.example.ems.exception.DuplicateEmployeeException;
import com.example.ems.exception.EmployeeNotFoundException;
import com.example.ems.repository.EmployeeRepository;
import com.example.ems.repository.UserRepository;
import com.example.ems.service.EmployeeService;
import com.example.ems.service.NotificationService;

import jakarta.persistence.EntityNotFoundException;

@Service
@Transactional(readOnly = true)
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public EmployeeServiceImpl(
            EmployeeRepository employeeRepository,
            UserRepository userRepository,
            NotificationService notificationService) {

        this.employeeRepository = employeeRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    // Add employee
    @Override
    @Transactional
    public Employee addEmployee(Employee employee) {
        if (employee == null) {
            throw new IllegalArgumentException("Employee details are required");
        }

        if (employeeRepository.existsByEmail(employee.getEmail())) {
            throw new DuplicateEmployeeException("Email already exists: " + employee.getEmail());
        }

        if (employeeRepository.existsByEmployeeCode(employee.getEmployeeCode())) {
            throw new DuplicateEmployeeException("Employee code already exists: " + employee.getEmployeeCode());
        }

        Employee savedEmployee = employeeRepository.save(employee);

        User user = getCurrentUser();
        if (user != null) {
            notificationService.createNotification(
                    user,
                    "New employee " + savedEmployee.getFullName() + " has been added to the system."
            );
        }

        return savedEmployee;
    }

    // Get all employees
    @Override
    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    // Get employee by ID
    @Override
    public Employee getEmployeeById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Employee ID is required");
        }
        return employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException("Employee not found with ID: " + id));
    }

    // Update employee
    @Override
    @Transactional
    public Employee updateEmployee(Long id, Employee employee) {
        if (id == null) {
            throw new IllegalArgumentException("Employee ID is required");
        }
        if (employee == null) {
            throw new IllegalArgumentException("Employee details are required");
        }

        Employee existingEmployee = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException("Employee not found with ID: " + id));

        if (employeeRepository.existsByEmailAndIdNot(employee.getEmail(), id)) {
            throw new DuplicateEmployeeException("Email already exists: " + employee.getEmail());
        }

        if (employeeRepository.existsByEmployeeCodeAndIdNot(employee.getEmployeeCode(), id)) {
            throw new DuplicateEmployeeException("Employee code already exists: " + employee.getEmployeeCode());
        }

        existingEmployee.setEmployeeCode(employee.getEmployeeCode());
        existingEmployee.setFirstName(employee.getFirstName());
        existingEmployee.setLastName(employee.getLastName());
        existingEmployee.setEmail(employee.getEmail());
        existingEmployee.setPhone(employee.getPhone());
        existingEmployee.setGender(employee.getGender());
        existingEmployee.setDateOfBirth(employee.getDateOfBirth());
        existingEmployee.setJoiningDate(employee.getJoiningDate());
        existingEmployee.setJobTitle(employee.getJobTitle());
        existingEmployee.setSalary(employee.getSalary());
        existingEmployee.setDepartment(employee.getDepartment());

        Employee updatedEmployee = employeeRepository.save(existingEmployee);

        User user = getCurrentUser();
        if (user != null) {
            notificationService.createNotification(
                    user,
                    "Employee " + updatedEmployee.getFullName() + " has been updated."
            );
        }

        return updatedEmployee;
    }

    // Delete employee
    @Override
    @Transactional
    public void deleteEmployee(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Employee ID is required");
        }
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException("Employee not found with ID: " + id));

        String employeeName = employee.getFullName();

        employeeRepository.delete(employee);

        User user = getCurrentUser();
        if (user != null) {
            notificationService.createNotification(
                    user,
                    "Employee " + employeeName + " has been deleted from the system."
            );
        }
    }

    // Deactivate employee
    @Override
    @Transactional
    public void deactivateEmployee(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Employee ID is required");
        }
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException("Employee not found with ID: " + id));

        if ("INACTIVE".equalsIgnoreCase(employee.getStatus())) {
            throw new IllegalStateException("Employee is already inactive");
        }

        employee.setStatus("INACTIVE");
        employeeRepository.save(employee);

        User user = getCurrentUser();
        if (user != null) {
            notificationService.createNotification(
                    user,
                    "Employee " + employee.getFullName() + " has been deactivated."
            );
        }
    }

    // Reactivate employee
    @Override
    @Transactional
    public void reactivateEmployee(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Employee ID is required");
        }
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException("Employee not found with ID: " + id));

        if ("ACTIVE".equalsIgnoreCase(employee.getStatus())) {
            throw new IllegalStateException("Employee is already active");
        }

        employee.setStatus("ACTIVE");
        employeeRepository.save(employee);

        User user = getCurrentUser();
        if (user != null) {
            notificationService.createNotification(
                    user,
                    "Employee " + employee.getFullName() + " has been reactivated."
            );
        }
    }

    // Get employee count
    @Override
    public long getEmployeeCount() {
        return employeeRepository.count();
    }

    // Get department with most employees
    @Override
    public Long getDepartmentIdWithMostEmployees() {
        List<Long> departmentIds = employeeRepository.findDepartmentIdsOrderByEmployeeCount();
        if (departmentIds.isEmpty()) {
            return null;
        }
        return departmentIds.get(0);
    }

    // Get currently logged-in user
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated() || authentication.getName() == null) {
            throw new AccessDeniedException("User is not authenticated");
        }

        return userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new EntityNotFoundException("Logged-in user not found: " + authentication.getName()));
    }
}
