package com.Ims.security.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.Ims.security.dto.RoleUpdateRequest;
import com.Ims.security.dto.UserResponse;
import com.Ims.security.dto.UserStatusUpdateRequest;
import com.Ims.security.service.AdminService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    // Get all users
    @GetMapping("/users")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        return ResponseEntity.ok(adminService.getAllUsers());
    }

    // Update user role
    @PutMapping("/users/{id}/role")
    public ResponseEntity<UserResponse> updateUserRole(
            @PathVariable Long id,
            @Valid @RequestBody RoleUpdateRequest request) {

        return ResponseEntity.ok(
                adminService.updateUserRole(id, request));
    }

    // Enable or disable user account
    @PutMapping("/users/{id}/status")
    public ResponseEntity<UserResponse> updateUserStatus(
            @PathVariable Long id,
            @Valid @RequestBody UserStatusUpdateRequest request) {

        return ResponseEntity.ok(
                adminService.updateUserStatus(id, request));
    }
    @PutMapping("/users/{id}/unlock")
public ResponseEntity<?> unlockUser(@PathVariable Long id) {

    return ResponseEntity.ok(
            adminService.unlockUser(id)
    );
}
}
