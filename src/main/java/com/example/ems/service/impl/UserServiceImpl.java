package com.example.ems.service.impl;

import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.ems.dto.UserResponseDto;
import com.example.ems.entity.Role;
import com.example.ems.entity.User;
import com.example.ems.repository.UserRepository;
import com.example.ems.service.UserService;

import jakarta.persistence.EntityNotFoundException;

@Service
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Get all users
    @Override
    public List<UserResponseDto> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(user -> new UserResponseDto(
                        user.getId(),
                        user.getUsername(),
                        user.getRole()
                ))
                .toList();
    }

    // Update user role
    @Override
    @Transactional
    public UserResponseDto updateUserRole(Long id, Role role) {
        if (id == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        if (role == null) {
            throw new IllegalArgumentException("User role cannot be null");
        }

        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found with ID: " + id));

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String loggedInUsername = authentication != null ? authentication.getName() : null;

        // Prevent users from removing their own ADMIN role
        if (user.getUsername().equals(loggedInUsername)
                && user.getRole() == Role.ADMIN
                && role != Role.ADMIN) {

            throw new AccessDeniedException("You cannot remove your own ADMIN role");
        }

        // Prevent removing the last ADMIN
        if (user.getRole() == Role.ADMIN && role != Role.ADMIN) {
            long adminCount = userRepository.findAll()
                    .stream()
                    .filter(u -> u.getRole() == Role.ADMIN)
                    .count();

            if (adminCount <= 1) {
                throw new IllegalStateException("Cannot remove the last ADMIN user from the system");
            }
        }

        user.setRole(role);
        User updatedUser = userRepository.save(user);

        return new UserResponseDto(
                updatedUser.getId(),
                updatedUser.getUsername(),
                updatedUser.getRole()
        );
    }

    // Delete user
    @Override
    @Transactional
    public void deleteUser(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }

        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found with ID: " + id));

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String loggedInUsername = authentication != null ? authentication.getName() : null;

        // Prevent deleting your own account
        if (user.getUsername().equals(loggedInUsername)) {
            throw new AccessDeniedException("You cannot delete your own account");
        }

        // Prevent deleting the last ADMIN
        if (user.getRole() == Role.ADMIN) {
            long adminCount = userRepository.findAll()
                    .stream()
                    .filter(u -> u.getRole() == Role.ADMIN)
                    .count();

            if (adminCount <= 1) {
                throw new IllegalStateException("Cannot delete the last ADMIN user from the system");
            }
        }

        userRepository.delete(user);
    }
}
