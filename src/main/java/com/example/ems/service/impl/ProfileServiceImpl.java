package com.example.ems.service.impl;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.ems.dto.ProfileResponseDto;
import com.example.ems.entity.Employee;
import com.example.ems.repository.EmployeeRepository;
import com.example.ems.service.ProfileService;

@Service
@Transactional(readOnly = true)
public class ProfileServiceImpl implements ProfileService {

    private final EmployeeRepository employeeRepository;

    public ProfileServiceImpl(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Override
    public ProfileResponseDto getMyProfile() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated() || authentication.getName() == null) {
            throw new AccessDeniedException("User is not authenticated");
        }

        String username = authentication.getName();
        Employee employee = employeeRepository.findByUserUsername(username).orElse(null);

        ProfileResponseDto response = new ProfileResponseDto();

        if (employee != null) {
            response.setEmployeeId(employee.getId());
            if (employee.getUser() != null) {
                response.setUsername(employee.getUser().getUsername());
                if (employee.getUser().getRole() != null) {
                    response.setRole(employee.getUser().getRole().name());
                }
            } else {
                response.setUsername(username);
            }

            response.setEmployeeCode(employee.getEmployeeCode());
            response.setFirstName(employee.getFirstName());
            response.setLastName(employee.getLastName());
            response.setEmail(employee.getEmail());
            response.setPhone(employee.getPhone());
            response.setGender(employee.getGender());
            response.setDateOfBirth(employee.getDateOfBirth());
            response.setJoiningDate(employee.getJoiningDate());
            response.setJobTitle(employee.getJobTitle());

            if (employee.getDepartment() != null) {
                response.setDepartmentName(employee.getDepartment().getDepartmentName());
            }

            return response;
        }

        response.setUsername(username);

        String role = authentication.getAuthorities().stream()
                .findFirst()
                .map(GrantedAuthority::getAuthority)
                .map(r -> r.replace("ROLE_", ""))
                .orElse("");

        response.setRole(role);

        return response;
    }
}
