package com.example.ems.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.ems.dto.ApiResponse;
import com.example.ems.dto.UserResponseDto;
import com.example.ems.entity.Role;
import com.example.ems.service.UserService;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<List<UserResponseDto>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @PutMapping("/{id}/role")
    public ResponseEntity<UserResponseDto> updateUserRole(
            @PathVariable Long id,
            @RequestBody Object rolePayload) {

        Role role = parseRolePayload(rolePayload);
        return ResponseEntity.ok(userService.updateUserRole(id, role));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok(ApiResponse.ok("User deleted successfully"));
    }

    private Role parseRolePayload(Object payload) {
        if (payload == null) {
            throw new IllegalArgumentException("Role payload cannot be null");
        }
        if (payload instanceof Role r) {
            return r;
        }
        if (payload instanceof String str) {
            return Role.fromString(str);
        }
        if (payload instanceof Map<?, ?> map) {
            Object roleObj = map.get("role");
            if (roleObj != null) {
                return Role.fromString(roleObj.toString());
            }
        }
        throw new IllegalArgumentException("Invalid role format: " + payload);
    }
}
