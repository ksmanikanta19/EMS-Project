package com.example.ems.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.example.ems.entity.Employee;

public interface EmployeeRepository
extends JpaRepository<Employee, Long> {

	long countByDepartmentId(Long departmentId);
	
	boolean existsByEmail(String email);
	
	boolean existsByEmployeeCode(String employeeCode);
	
	Optional<Employee> findByUserUsername(String username);
	
	boolean existsByEmailAndIdNot(String email, Long id);
	
	boolean existsByEmployeeCodeAndIdNot(
	    String employeeCode, Long id);
	
	@Query("""
		    SELECT e.department.id
		    FROM Employee e
		    WHERE e.department IS NOT NULL
		    GROUP BY e.department.id
		    ORDER BY COUNT(e) DESC
		""")
		List<Long> findDepartmentIdsOrderByEmployeeCount();

}