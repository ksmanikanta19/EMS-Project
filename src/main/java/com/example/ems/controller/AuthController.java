package com.example.ems.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.ems.dto.LoginRequest;
import com.example.ems.dto.LoginResponse;
import com.example.ems.dto.RegistrationRequest;
import com.example.ems.dto.UserResponseDto;
import com.example.ems.entity.User;
import com.example.ems.service.AuthService;
import com.example.ems.util.JwtUtil;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final JwtUtil jwtUtil;

    public AuthController(
            AuthService authService,
            JwtUtil jwtUtil) {

        this.authService = authService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponseDto> register(
            @Valid @RequestBody RegistrationRequest request) {

        User user = authService.register(request);

        UserResponseDto response = new UserResponseDto(
                user.getId(),
                user.getUsername(),
                user.getRole()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request) {

        // Authenticate user
        User user = authService.authenticate(request);

        if (user == null) {
            throw new BadCredentialsException("Invalid username or password");
        }

        // Validate user role
        if (user.getRole() == null) {
            throw new BadCredentialsException("User role is not assigned");
        }

        // Generate JWT token
        String role = user.getRole().name();
        String token = jwtUtil.generateToken(user.getUsername(), role);

        // Prepare response
        LoginResponse response = new LoginResponse(
                token,
                user.getUsername(),
                role
        );

        return ResponseEntity.ok(response);
    }
}
