package com.example.ems.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.example.ems.entity.Department;
import com.example.ems.repository.DepartmentRepository;

import jakarta.persistence.EntityNotFoundException;

class DepartmentServiceImplTest {

    @Mock
    private DepartmentRepository departmentRepository;

    private DepartmentServiceImpl departmentService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        departmentService = new DepartmentServiceImpl(departmentRepository);
    }

    @Test
    void testAddDepartmentSuccess() {
        Department dept = new Department("IT", "DEP-IT", "Building A");
        when(departmentRepository.existsByDepartmentCode("DEP-IT")).thenReturn(false);
        when(departmentRepository.save(any(Department.class))).thenAnswer(i -> i.getArgument(0));

        Department result = departmentService.addDepartment(dept);
        assertNotNull(result);
        assertEquals("IT", result.getDepartmentName());
        assertEquals("DEP-IT", result.getDepartmentCode());
        verify(departmentRepository).save(dept);
    }

    @Test
    void testAddDepartmentDuplicateCode() {
        Department dept = new Department("IT", "DEP-IT", "Building A");
        when(departmentRepository.existsByDepartmentCode("DEP-IT")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> departmentService.addDepartment(dept));
    }

    @Test
    void testGetDepartmentByIdFound() {
        Department dept = new Department("HR", "DEP-HR", "Building B");
        dept.setId(1L);
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(dept));

        Department result = departmentService.getDepartmentById(1L);
        assertNotNull(result);
        assertEquals("HR", result.getDepartmentName());
    }

    @Test
    void testGetDepartmentByIdNotFound() {
        when(departmentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> departmentService.getDepartmentById(99L));
    }

    @Test
    void testGetAllDepartments() {
        Department d1 = new Department("IT", "DEP-IT", "Building A");
        Department d2 = new Department("HR", "DEP-HR", "Building B");
        when(departmentRepository.findAll()).thenReturn(List.of(d1, d2));

        List<Department> list = departmentService.getAllDepartments();
        assertEquals(2, list.size());
    }
}

