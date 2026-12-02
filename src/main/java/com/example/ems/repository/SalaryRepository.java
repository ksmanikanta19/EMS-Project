package com.example.ems.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.ems.entity.Salary;

public interface SalaryRepository
        extends JpaRepository<Salary, Long> {

    List<Salary> findByEmployeeId(Long employeeId);

    List<Salary> findBySalaryMonth(LocalDate salaryMonth);

    List<Salary> findByEmployeeIdAndSalaryMonth(
            Long employeeId,
            LocalDate salaryMonth);

    List<Salary> findByPaymentStatus(String paymentStatus);

    long countByPaymentStatus(String paymentStatus);

    boolean existsByEmployeeIdAndSalaryMonth(
            Long employeeId,
            LocalDate salaryMonth);
}