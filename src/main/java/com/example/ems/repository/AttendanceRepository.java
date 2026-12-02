package com.example.ems.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.ems.entity.Attendance;
import com.example.ems.entity.AttendanceStatus;

public interface AttendanceRepository extends JpaRepository<Attendance, Long>{
	
	List<Attendance> findByEmployeeId(Long employeeId);
	
	List<Attendance> findByAttendanceDate(LocalDate attendanceDate);
	
	List<Attendance> findByAttendanceDateBetween(
	        LocalDate startDate,
	        LocalDate endDate
	);
	
	List<Attendance> findByEmployeeIdAndAttendanceDateBetween(
	        Long employeeId,
	        LocalDate startDate,
	        LocalDate endDate);
	
	long countByEmployeeIdAndStatus(
	        Long employeeId,
	        AttendanceStatus status);
	
	long countByEmployeeIdAndAttendanceDateBetweenAndStatus(
	        Long employeeId,
	        LocalDate startDate,
	        LocalDate endDate,
	        AttendanceStatus status);
	
	long countByEmployeeIdAndAttendanceDateBetween(
	        Long employeeId,
	        LocalDate startDate,
	        LocalDate endDate);
	
	boolean existsByEmployeeIdAndAttendanceDate(
	        Long employeeId,
	        LocalDate attendanceDate);
	
	boolean existsByEmployeeIdAndAttendanceDateAndIdNot(
	        Long employeeId,
	        LocalDate attendanceDate,
	        Long id);
	
	long countByAttendanceDateAndStatus(
            LocalDate attendanceDate,
            AttendanceStatus status);
}
