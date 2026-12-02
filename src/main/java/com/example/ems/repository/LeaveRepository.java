
package com.example.ems.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.ems.entity.Leave;
import com.example.ems.entity.LeaveStatus;
import com.example.ems.entity.LeaveType;

public interface LeaveRepository extends JpaRepository<Leave, Long> {

    List<Leave> findByEmployeeId(Long employeeId);

    List<Leave> findByStatus(LeaveStatus status);

    List<Leave> findByEmployeeIdAndStatus(
            Long employeeId,
            LeaveStatus status);

    // Leaves whose start date falls inside the selected range
    List<Leave> findByStartDateBetween(
            LocalDate startDate,
            LocalDate endDate);

    List<Leave> findByEmployeeIdAndStartDateBetween(
            Long employeeId,
            LocalDate startDate,
            LocalDate endDate);

    // Find overlapping leaves for an employee
    List<Leave> findByEmployeeIdAndStatusInAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            Long employeeId,
            List<LeaveStatus> statuses,
            LocalDate endDate,
            LocalDate startDate);

    // NEW: Find all leaves that overlap a date range
    List<Leave> findByStartDateLessThanEqualAndEndDateGreaterThanEqual(
            LocalDate endDate,
            LocalDate startDate);

    // NEW: Find one employee's leaves that overlap a date range
    List<Leave> findByEmployeeIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            Long employeeId,
            LocalDate endDate,
            LocalDate startDate);

    long countByEmployeeIdAndStatus(
            Long employeeId,
            LeaveStatus status);

    long countByEmployeeId(Long employeeId);

    long countByStatus(LeaveStatus status);

    long countByLeaveTypeAndStatus(
            LeaveType leaveType,
            LeaveStatus status);
}
