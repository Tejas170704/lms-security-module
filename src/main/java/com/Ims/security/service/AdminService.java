
package com.Ims.security.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.Ims.security.dto.RoleUpdateRequest;
import com.Ims.security.dto.UserResponse;
import com.Ims.security.dto.UserStatusUpdateRequest;
import com.Ims.security.entity.User;
import com.Ims.security.repository.UserRepository;
import com.Ims.security.entity.Role;

@Service
public class AdminService {

    private final UserRepository userRepository;

    public AdminService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Get all registered users
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(UserResponse::new)
                .toList();
    }

    // Update user role
    @Transactional
    public UserResponse updateUserRole(
            Long userId,
            RoleUpdateRequest request) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException("User not found with ID: " + userId));

        Role newRole = request.getRole();

        if (newRole == null) {
            throw new RuntimeException("Role cannot be null");
        }

        user.setRole(newRole);

        User updatedUser = userRepository.save(user);

        return new UserResponse(updatedUser);
    }

    // Enable or disable user account
    @Transactional
    public UserResponse updateUserStatus(
            Long userId,
            UserStatusUpdateRequest request) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException("User not found with ID: " + userId));

        if (request.getEnabled() == null) {
            throw new RuntimeException("Enabled status cannot be null");
        }

        user.setEnabled(request.getEnabled());

        User updatedUser = userRepository.save(user);

        return new UserResponse(updatedUser);
    }
    @Transactional
public String unlockUser(Long id) {

    User user = userRepository.findById(id)
            .orElseThrow(() ->
                    new RuntimeException("User not found"));

    user.setAccountLocked(false);
    user.setFailedLoginAttempts(0);
    user.setLockTime(null);

    userRepository.save(user);

    return "User account unlocked successfully";
}
}
