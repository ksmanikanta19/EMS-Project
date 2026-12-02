package com.example.ems.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.ems.dto.ApiResponse;
import com.example.ems.dto.SalaryRequestDto;
import com.example.ems.dto.SalaryResponseDto;
import com.example.ems.service.SalaryService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/salary")
public class SalaryController {

    private final SalaryService salaryService;

    public SalaryController(SalaryService salaryService) {
        this.salaryService = salaryService;
    }

    // Create salary
    @PostMapping
    public ResponseEntity<SalaryResponseDto> addSalary(
            @Valid @RequestBody SalaryRequestDto request) {

        SalaryResponseDto saved = salaryService.addSalary(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // Get all salaries
    @GetMapping
    public ResponseEntity<List<SalaryResponseDto>> getAllSalaries() {
        return ResponseEntity.ok(salaryService.getAllSalaries());
    }

    // Get salary by ID
    @GetMapping("/{id}")
    public ResponseEntity<SalaryResponseDto> getSalaryById(@PathVariable Long id) {
        return ResponseEntity.ok(salaryService.getSalaryById(id));
    }

    // Get all salaries of an employee
    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<SalaryResponseDto>> getSalariesByEmployee(
            @PathVariable Long employeeId) {

        return ResponseEntity.ok(salaryService.getSalariesByEmployee(employeeId));
    }

    // Get employee salary for a particular month
    @GetMapping("/employee/{employeeId}/month")
    public ResponseEntity<SalaryResponseDto> getEmployeeSalaryForMonth(
            @PathVariable Long employeeId,
            @RequestParam LocalDate salaryMonth) {

        return ResponseEntity.ok(salaryService.getEmployeeSalaryForMonth(employeeId, salaryMonth));
    }

    // Get all salaries for a month
    @GetMapping("/month")
    public ResponseEntity<List<SalaryResponseDto>> getSalariesByMonth(
            @RequestParam LocalDate salaryMonth) {

        return ResponseEntity.ok(salaryService.getSalariesByMonth(salaryMonth));
    }

    // Get salaries by payment status
    @GetMapping("/status/{paymentStatus}")
    public ResponseEntity<List<SalaryResponseDto>> getSalariesByPaymentStatus(
            @PathVariable String paymentStatus) {

        return ResponseEntity.ok(salaryService.getSalariesByPaymentStatus(paymentStatus));
    }

    // Update salary
    @PutMapping("/{id}")
    public ResponseEntity<SalaryResponseDto> updateSalary(
            @PathVariable Long id,
            @Valid @RequestBody SalaryRequestDto request) {

        return ResponseEntity.ok(salaryService.updateSalary(id, request));
    }

    // Mark salary as paid
    @PutMapping("/{id}/paid")
    public ResponseEntity<ApiResponse<Void>> markSalaryAsPaid(@PathVariable Long id) {
        salaryService.markSalaryAsPaid(id);
        return ResponseEntity.ok(ApiResponse.ok("Salary marked as paid successfully"));
    }

    // Delete salary
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSalary(@PathVariable Long id) {
        salaryService.deleteSalary(id);
        return ResponseEntity.noContent().build();
    }
}
