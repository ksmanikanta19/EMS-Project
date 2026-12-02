package com.example.ems.service;

import java.time.LocalDate;
import java.util.List;

import com.example.ems.dto.SalaryRequestDto;
import com.example.ems.dto.SalaryResponseDto;

public interface SalaryService {

    SalaryResponseDto addSalary(
            SalaryRequestDto request);

    List<SalaryResponseDto> getAllSalaries();

    SalaryResponseDto getSalaryById(
            Long id);

    List<SalaryResponseDto> getSalariesByEmployee(
            Long employeeId);

    SalaryResponseDto getEmployeeSalaryForMonth(
            Long employeeId,
            LocalDate salaryMonth);

    List<SalaryResponseDto> getSalariesByMonth(
            LocalDate salaryMonth);

    List<SalaryResponseDto> getSalariesByPaymentStatus(
            String paymentStatus);

    SalaryResponseDto updateSalary(
            Long id,
            SalaryRequestDto request);

    void markSalaryAsPaid(
            Long id);

    void deleteSalary(
            Long id);
}