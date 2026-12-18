package com.vaultpay.service;

import java.util.List;

import com.vaultpay.dto.ChangePasswordRequest;
import com.vaultpay.dto.UpdateProfileRequest;
import com.vaultpay.dto.UserProfileResponse;
import com.vaultpay.entity.Role;
import com.vaultpay.entity.User;
import com.vaultpay.entity.UserStatus;

/**
 * Service interface for user registration, profile, password, role, and status management.
 */
public interface UserService {

    User registerUser(User user);

    User getUserById(Long userId);

    User getUserByEmail(String email);

    List<User> getAllUsers();

    User updateUser(Long userId, User user);

    void deleteUser(Long userId);

    UserProfileResponse getUserProfile(Long userId);

    UserProfileResponse getUserProfileByEmail(String email);

    List<UserProfileResponse> getAllUserProfiles();

    UserProfileResponse updateProfile(Long userId, UpdateProfileRequest request);

    void changePassword(Long userId, ChangePasswordRequest request);

    UserProfileResponse updateUserRole(Long userId, Role role);

    UserProfileResponse updateUserStatus(Long userId, UserStatus status);
}
