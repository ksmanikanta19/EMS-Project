package com.example.ems.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.example.ems.entity.User;
import com.example.ems.filter.JwtFilter;
import com.example.ems.repository.UserRepository;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtFilter jwtFilter;
    private final UserRepository userRepository;

    public SecurityConfig(JwtFilter jwtFilter, UserRepository userRepository) {
        this.jwtFilter = jwtFilter;
        this.userRepository = userRepository;
    }

    @Bean
    public UserDetailsService userDetailsService() {
        return username -> {
            User user = userRepository.findByUsername(username.trim())
                    .orElseThrow(() -> new UsernameNotFoundException(
                            "User not found: " + username));

            if (user.getRole() == null) {
                throw new UsernameNotFoundException(
                        "User role is not assigned: " + username);
            }

            UserDetails userDetails = org.springframework.security.core.userdetails.User
                    .withUsername(user.getUsername())
                    .password(user.getPassword())
                    .authorities(List.of(new SimpleGrantedAuthority(
                            "ROLE_" + user.getRole().name())))
                    .build();

            return userDetails;
        };
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.disable())
            .cors(cors -> {})
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .authorizeHttpRequests(auth -> auth
                // Allow CORS preflight requests
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                // Login and registration
                .requestMatchers("/auth/**").permitAll()

                // Only ADMIN can manage departments
                .requestMatchers("/departments/**").hasRole("ADMIN")

                // ADMIN and HR can manage employees
                .requestMatchers("/employees/**").hasAnyRole("ADMIN", "HR")

                // Attendance
                .requestMatchers("/attendance/**").hasAnyRole("ADMIN", "HR", "EMPLOYEE")

                // Leaves
                .requestMatchers("/leaves/**").hasAnyRole("ADMIN", "HR", "EMPLOYEE")

                // Salary
                .requestMatchers("/salary/**").hasAnyRole("ADMIN", "HR", "EMPLOYEE")

                // Dashboard
                .requestMatchers("/dashboard", "/dashboard/**").hasAnyRole("ADMIN", "HR", "EMPLOYEE")

                // Analytics
                .requestMatchers("/analytics/**").hasAnyRole("ADMIN", "HR")

                // Users management
                .requestMatchers("/users/**").hasRole("ADMIN")

                // Profile
                .requestMatchers("/profile", "/profile/**").hasAnyRole("ADMIN", "HR", "EMPLOYEE")

                // Notifications
                .requestMatchers("/notifications/**").hasAnyRole("ADMIN", "HR", "EMPLOYEE")

                // AI Assistant
                .requestMatchers("/ai/**").hasAnyRole("ADMIN", "HR", "EMPLOYEE")

                // All other endpoints require authentication
                .anyRequest().authenticated()
            )
            // Execute JWT filter before username/password authentication
            .addFilterBefore(
                jwtFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}
