package com.example.ems.ai;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.example.ems.entity.Department;
import com.example.ems.service.DepartmentService;
import com.example.ems.service.EmployeeService;

class AIServiceImplTest {

    @Mock
    private EmployeeService employeeService;

    @Mock
    private DepartmentService departmentService;

    private AIServiceImpl aiService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        aiService = new AIServiceImpl(employeeService, departmentService);
    }

    @Test
    void testAskAIWithNullQuestion() {
        String answer = aiService.askAI(null);
        assertNotNull(answer);
        assertTrue(answer.contains("Please provide a question"));
    }

    @Test
    void testAskAIWithEmptyQuestion() {
        String answer = aiService.askAI("   ");
        assertNotNull(answer);
        assertTrue(answer.contains("Please provide a question"));
    }

    @Test
    void testTotalEmployeeCount() {
        when(employeeService.getEmployeeCount()).thenReturn(42L);

        String answer = aiService.askAI("how many employees are there in the company?");
        assertTrue(answer.contains("42"));
    }

    @Test
    void testDepartmentWithMostEmployees() {
        when(employeeService.getDepartmentIdWithMostEmployees()).thenReturn(1L);
        Department dept = new Department("Engineering", "ENG", "Floor 3");
        when(departmentService.getDepartmentById(1L)).thenReturn(dept);

        String answer = aiService.askAI("which department has the most employees?");
        assertTrue(answer.contains("Engineering"));
    }

    @Test
    void testLeaveQuestion() {
        String answer = aiService.askAI("How do I apply for leave?");
        assertTrue(answer.contains("leave tracking"));
    }
}

