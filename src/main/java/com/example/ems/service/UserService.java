package com.example.ems.service;

import java.util.List;

import com.example.ems.dto.UserResponseDto;
import com.example.ems.entity.Role;

public interface UserService {

    List<UserResponseDto> getAllUsers();

    UserResponseDto updateUserRole(Long id, Role role);
    
    void deleteUser(Long id);
}