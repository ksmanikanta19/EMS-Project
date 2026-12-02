package com.example.ems.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.ems.dto.RegistrationRequest;
import com.example.ems.entity.Role;
import com.example.ems.entity.User;
import com.example.ems.exception.DuplicateUserException;
import com.example.ems.repository.UserRepository;

class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        authService = new AuthServiceImpl(userRepository, passwordEncoder);
    }

    @Test
    void registerCreatesEmployeeWithEncodedPassword() {
        RegistrationRequest request =
                new RegistrationRequest("newemployee", "password123");

        when(userRepository.findByUsername("newemployee"))
                .thenReturn(Optional.empty());
        when(passwordEncoder.encode("password123"))
                .thenReturn("encoded-password");
        when(userRepository.save(org.mockito.ArgumentMatchers.any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User registered = authService.register(request);

        assertEquals("newemployee", registered.getUsername());
        assertEquals("encoded-password", registered.getPassword());
        assertEquals(Role.EMPLOYEE, registered.getRole());
        verify(passwordEncoder).encode("password123");
    }

    @Test
    void registerRejectsDuplicateUsername() {
        RegistrationRequest request =
                new RegistrationRequest("existing", "password123");

        when(userRepository.findByUsername("existing"))
                .thenReturn(Optional.of(new User()));

        assertThrows(DuplicateUserException.class,
                () -> authService.register(request));
    }

    @Test
    void registerRejectsShortPassword() {
        RegistrationRequest request =
                new RegistrationRequest("newemployee", "short");

        assertThrows(IllegalArgumentException.class,
                () -> authService.register(request));
    }
}
