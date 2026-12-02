package com.example.ems.service;

import com.example.ems.dto.LoginRequest;
import com.example.ems.dto.RegistrationRequest;
import com.example.ems.entity.User;

public interface AuthService {

    User authenticate(LoginRequest request);

    User register(RegistrationRequest request);
}