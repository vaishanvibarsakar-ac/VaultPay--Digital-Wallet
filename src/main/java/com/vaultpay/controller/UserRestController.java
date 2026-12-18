package com.vaultpay.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.vaultpay.dto.ChangePasswordRequest;
import com.vaultpay.dto.UpdateProfileRequest;
import com.vaultpay.dto.UserProfileResponse;
import com.vaultpay.entity.Role;
import com.vaultpay.entity.UserStatus;
import com.vaultpay.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * REST endpoints for authenticated user profile/password management and admin role/status management.
 */
@RestController
@RequiredArgsConstructor
public class UserRestController {

    private final UserService userService;

    @GetMapping("/api/users/me")
    public ResponseEntity<UserProfileResponse> getCurrentUserProfile(Authentication authentication) {
        return ResponseEntity.ok(userService.getUserProfileByEmail(authentication.getName()));
    }

    @PutMapping("/api/users/me")
    public ResponseEntity<UserProfileResponse> updateCurrentUserProfile(
            Authentication authentication,
            @Valid @RequestBody UpdateProfileRequest request) {
        UserProfileResponse current = userService.getUserProfileByEmail(authentication.getName());
        return ResponseEntity.ok(userService.updateProfile(current.getUserId(), request));
    }

    @PutMapping("/api/users/me/password")
    public ResponseEntity<Map<String, String>> changeCurrentUserPassword(
            Authentication authentication,
            @Valid @RequestBody ChangePasswordRequest request) {
        UserProfileResponse current = userService.getUserProfileByEmail(authentication.getName());
        userService.changePassword(current.getUserId(), request);
        return ResponseEntity.ok(Map.of("message", "Password changed successfully"));
    }

    @GetMapping("/api/admin/users")
    public ResponseEntity<List<UserProfileResponse>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUserProfiles());
    }

    @PatchMapping("/api/admin/users/{userId}/role")
    public ResponseEntity<UserProfileResponse> updateUserRole(
            @PathVariable Long userId,
            @RequestParam Role role) {
        return ResponseEntity.ok(userService.updateUserRole(userId, role));
    }

    @PatchMapping("/api/admin/users/{userId}/status")
    public ResponseEntity<UserProfileResponse> updateUserStatus(
            @PathVariable Long userId,
            @RequestParam UserStatus status) {
        return ResponseEntity.ok(userService.updateUserStatus(userId, status));
    }
}
