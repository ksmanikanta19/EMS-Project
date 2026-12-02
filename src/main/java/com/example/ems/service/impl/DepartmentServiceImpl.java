package com.example.ems.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.ems.entity.Department;
import com.example.ems.repository.DepartmentRepository;
import com.example.ems.service.DepartmentService;

import jakarta.persistence.EntityNotFoundException;

@Service
@Transactional(readOnly = true)
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentRepository departmentRepository;

    public DepartmentServiceImpl(DepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }

    // Add department
    @Override
    @Transactional
    public Department addDepartment(Department department) {
        if (department == null) {
            throw new IllegalArgumentException("Department details are required");
        }

        if (departmentRepository.existsByDepartmentCode(department.getDepartmentCode())) {
            throw new IllegalArgumentException("Department code already exists: " + department.getDepartmentCode());
        }

        return departmentRepository.save(department);
    }

    // Get all departments
    @Override
    public List<Department> getAllDepartments() {
        return departmentRepository.findAll();
    }

    // Get department by ID
    @Override
    public Department getDepartmentById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Department ID is required");
        }
        return departmentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Department not found with ID: " + id));
    }

    // Update department
    @Override
    @Transactional
    public Department updateDepartment(Long id, Department department) {
        if (id == null) {
            throw new IllegalArgumentException("Department ID is required");
        }
        if (department == null) {
            throw new IllegalArgumentException("Department details are required");
        }

        Department existingDepartment = departmentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Department not found with ID: " + id));

        if (departmentRepository.existsByDepartmentCodeAndIdNot(department.getDepartmentCode(), id)) {
            throw new IllegalArgumentException("Department code already exists: " + department.getDepartmentCode());
        }

        existingDepartment.setDepartmentName(department.getDepartmentName());
        existingDepartment.setDepartmentCode(department.getDepartmentCode());
        existingDepartment.setLocation(department.getLocation());

        return departmentRepository.save(existingDepartment);
    }

    // Delete department
    @Override
    @Transactional
    public void deleteDepartment(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Department ID is required");
        }
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Department not found with ID: " + id));

        departmentRepository.delete(department);
    }
}
