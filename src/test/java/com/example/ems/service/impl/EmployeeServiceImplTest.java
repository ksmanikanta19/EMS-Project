package com.example.ems.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import com.example.ems.entity.Employee;
import com.example.ems.entity.Role;
import com.example.ems.entity.User;
import com.example.ems.exception.DuplicateEmployeeException;
import com.example.ems.exception.EmployeeNotFoundException;
import com.example.ems.repository.EmployeeRepository;
import com.example.ems.repository.UserRepository;
import com.example.ems.service.NotificationService;

class EmployeeServiceImplTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private NotificationService notificationService;

    private EmployeeServiceImpl employeeService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        employeeService = new EmployeeServiceImpl(employeeRepository, userRepository, notificationService);

        User currentUser = new User(1L, "admin", "password", Role.ADMIN);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("admin", "password", java.util.List.of()));
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(currentUser));
    }

    @Test
    void testAddEmployeeSuccess() {
        Employee emp = new Employee();
        emp.setEmployeeCode("EMP001");
        emp.setFirstName("Alice");
        emp.setLastName("Smith");
        emp.setEmail("alice@example.com");
        emp.setJoiningDate(LocalDate.now());

        when(employeeRepository.existsByEmail("alice@example.com")).thenReturn(false);
        when(employeeRepository.existsByEmployeeCode("EMP001")).thenReturn(false);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArgument(0));

        Employee result = employeeService.addEmployee(emp);
        assertNotNull(result);
        assertEquals("Alice Smith", result.getFullName());
        verify(employeeRepository).save(emp);
        verify(notificationService).createNotification(any(User.class), contains("Alice Smith"));
    }

    @Test
    void testAddEmployeeWithoutLastName() {
        Employee emp = new Employee();
        emp.setEmployeeCode("EMP002");
        emp.setFirstName("Bob");
        emp.setEmail("bob@example.com");
        emp.setJoiningDate(LocalDate.now());

        when(employeeRepository.existsByEmail("bob@example.com")).thenReturn(false);
        when(employeeRepository.existsByEmployeeCode("EMP002")).thenReturn(false);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArgument(0));

        Employee result = employeeService.addEmployee(emp);
        assertNotNull(result);
        assertEquals("Bob", result.getFullName());
        verify(notificationService).createNotification(any(User.class), contains("Bob has been added"));
    }

    @Test
    void testAddEmployeeDuplicateEmail() {
        Employee emp = new Employee();
        emp.setEmployeeCode("EMP001");
        emp.setFirstName("Alice");
        emp.setEmail("alice@example.com");

        when(employeeRepository.existsByEmail("alice@example.com")).thenReturn(true);

        assertThrows(DuplicateEmployeeException.class, () -> employeeService.addEmployee(emp));
    }

    @Test
    void testGetEmployeeByIdNotFound() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(EmployeeNotFoundException.class, () -> employeeService.getEmployeeById(99L));
    }

    @Test
    void testDeactivateEmployeeAlreadyInactive() {
        Employee emp = new Employee();
        emp.setId(1L);
        emp.setFirstName("Charlie");
        emp.setStatus("INACTIVE");
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(emp));

        assertThrows(IllegalStateException.class, () -> employeeService.deactivateEmployee(1L));
    }

    @Test
    void testDeactivateEmployeeSuccess() {
        Employee emp = new Employee();
        emp.setId(1L);
        emp.setFirstName("Charlie");
        emp.setStatus("ACTIVE");
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(emp));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArgument(0));

        employeeService.deactivateEmployee(1L);
        assertEquals("INACTIVE", emp.getStatus());
        verify(employeeRepository).save(emp);
    }
}

