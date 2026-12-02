package com.example.ems.ai;

import org.springframework.stereotype.Service;

import com.example.ems.entity.Department;
import com.example.ems.service.DepartmentService;
import com.example.ems.service.EmployeeService;

@Service
public class AIServiceImpl implements AIService {

    private final EmployeeService employeeService;
    private final DepartmentService departmentService;

    public AIServiceImpl(
            EmployeeService employeeService,
            DepartmentService departmentService) {

        this.employeeService = employeeService;
        this.departmentService = departmentService;
    }

    @Override
    public String askAI(String question) {
        if (question == null || question.isBlank()) {
            return "Please provide a question. You can ask me about employee counts, departments, leaves, attendance, or salaries.";
        }

        String normalizedQuestion = question.toLowerCase().trim();

        // 1. TOTAL EMPLOYEE COUNT
        if (normalizedQuestion.contains("how many employees")
                || normalizedQuestion.contains("employee count")
                || normalizedQuestion.contains("total employees")) {

            long count = employeeService.getEmployeeCount();
            return "There are currently " + count + " employees registered in the organization.";
        }

        // 2. DEPARTMENT WITH MOST EMPLOYEES
        if (normalizedQuestion.contains("which department")
                && (normalizedQuestion.contains("most employees") || normalizedQuestion.contains("largest"))) {

            Long departmentId = employeeService.getDepartmentIdWithMostEmployees();

            if (departmentId == null) {
                return "There are no employees currently assigned to any department.";
            }

            Department department = departmentService.getDepartmentById(departmentId);
            if (department == null) {
                return "Department information could not be found.";
            }

            return department.getDepartmentName() + " has the highest number of employees in the organization.";
        }

        // 3. EMPLOYEE RELATED QUESTION
        if (normalizedQuestion.contains("employee")) {
            return "I can help you with employee records, including employee codes, profiles, joining dates, and departments.";
        }

        // 4. LEAVE RELATED QUESTION
        if (normalizedQuestion.contains("leave")) {
            return "I can help with leave tracking, including applied leaves, approvals, rejections, and leave statistics.";
        }

        // 5. ATTENDANCE RELATED QUESTION
        if (normalizedQuestion.contains("attendance")
                || normalizedQuestion.contains("absent")
                || normalizedQuestion.contains("present")) {

            return "I can help analyze attendance records, monthly summaries, present counts, and attendance percentages.";
        }

        // 6. SALARY RELATED QUESTION
        if (normalizedQuestion.contains("salary")
                || normalizedQuestion.contains("payroll")
                || normalizedQuestion.contains("pay")) {

            return "I can provide insights into salary records, payroll analytics, allowances, and payment statuses.";
        }

        // 7. DEFAULT RESPONSE
        return "I am your EMS AI Assistant. You can ask me about employee counts, top departments, attendance metrics, leave applications, or salary information.";
    }
}
