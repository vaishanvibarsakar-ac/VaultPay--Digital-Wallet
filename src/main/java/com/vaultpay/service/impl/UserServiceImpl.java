package com.vaultpay.service.impl;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vaultpay.dto.ChangePasswordRequest;
import com.vaultpay.dto.UpdateProfileRequest;
import com.vaultpay.dto.UserProfileResponse;
import com.vaultpay.entity.Role;
import com.vaultpay.entity.User;
import com.vaultpay.entity.UserStatus;
import com.vaultpay.repository.UserRepository;
import com.vaultpay.service.UserService;
import com.vaultpay.service.WalletService;

/**
 * Implements user account, profile, password, role, and status management.
 */
@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final WalletService walletService;

    public UserServiceImpl(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            WalletService walletService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.walletService = walletService;
    }

    @Override
    public User registerUser(User user) {
        String normalizedEmail = normalizeEmail(user.getEmail());
        String normalizedPhone = normalizePhone(user.getPhone());

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new RuntimeException("Email already registered");
        }

        if (normalizedPhone != null && userRepository.existsByPhone(normalizedPhone)) {
            throw new RuntimeException("Phone number already registered");
        }

        user.setEmail(normalizedEmail);
        user.setPhone(normalizedPhone);
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        User savedUser = userRepository.save(user);

        if (savedUser.getRole() == Role.CUSTOMER) {
            walletService.createWallet(savedUser.getId());
        }

        return savedUser;
    }

    @Override
    @Transactional(readOnly = true)
    public User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @Override
    @Transactional(readOnly = true)
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(normalizeEmail(email))
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public User updateUser(Long userId, User updatedUser) {
        User existingUser = getUserById(userId);
        String normalizedPhone = normalizePhone(updatedUser.getPhone());

        if (normalizedPhone != null && userRepository.existsByPhoneAndIdNot(normalizedPhone, userId)) {
            throw new RuntimeException("Phone number already registered");
        }

        existingUser.setFullName(updatedUser.getFullName().trim());
        existingUser.setPhone(normalizedPhone);

        return userRepository.save(existingUser);
    }

    @Override
    public void deleteUser(Long userId) {
        User existingUser = getUserById(userId);
        userRepository.delete(existingUser);
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getUserProfile(Long userId) {
        return toProfileResponse(getUserById(userId));
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getUserProfileByEmail(String email) {
        return toProfileResponse(getUserByEmail(email));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserProfileResponse> getAllUserProfiles() {
        return userRepository.findAll().stream()
                .map(this::toProfileResponse)
                .toList();
    }

    @Override
    public UserProfileResponse updateProfile(Long userId, UpdateProfileRequest request) {
        User existingUser = getUserById(userId);
        String normalizedPhone = normalizePhone(request.getPhone());

        if (normalizedPhone != null && userRepository.existsByPhoneAndIdNot(normalizedPhone, userId)) {
            throw new RuntimeException("Phone number already registered");
        }

        existingUser.setFullName(request.getFullName().trim());
        existingUser.setPhone(normalizedPhone);

        return toProfileResponse(userRepository.save(existingUser));
    }

    @Override
    public void changePassword(Long userId, ChangePasswordRequest request) {
        User existingUser = getUserById(userId);

        if (!passwordEncoder.matches(request.getCurrentPassword(), existingUser.getPassword())) {
            throw new RuntimeException("Current password is incorrect");
        }

        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new RuntimeException("New password and confirm password do not match");
        }

        existingUser.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(existingUser);
    }

    @Override
    public UserProfileResponse updateUserRole(Long userId, Role role) {
        if (role == null) {
            throw new RuntimeException("Role is required");
        }
        User existingUser = getUserById(userId);
        existingUser.setRole(role);
        return toProfileResponse(userRepository.save(existingUser));
    }

    @Override
    public UserProfileResponse updateUserStatus(Long userId, UserStatus status) {
        if (status == null) {
            throw new RuntimeException("User status is required");
        }
        User existingUser = getUserById(userId);
        existingUser.setStatus(status);
        return toProfileResponse(userRepository.save(existingUser));
    }

    private UserProfileResponse toProfileResponse(User user) {
        return UserProfileResponse.builder()
                .userId(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .role(user.getRole().name())
                .status(user.getStatus().name())
                .createdAt(user.getCreatedAt())
                .build();
    }

    private String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }

    private String normalizePhone(String phone) {
        if (phone == null || phone.isBlank()) {
            return null;
        }
        return phone.trim();
    }
}
