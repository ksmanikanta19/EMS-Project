package com.example.ems.service;

import java.util.List;

import com.example.ems.entity.Employee;

public interface EmployeeService {

    Employee addEmployee(Employee employee);

    List<Employee> getAllEmployees();

    Employee getEmployeeById(Long id);

    Employee updateEmployee(Long id, Employee employee);

    void deleteEmployee(Long id);

    void deactivateEmployee(Long id);

    void reactivateEmployee(Long id);

    long getEmployeeCount();
    
    Long getDepartmentIdWithMostEmployees();
}