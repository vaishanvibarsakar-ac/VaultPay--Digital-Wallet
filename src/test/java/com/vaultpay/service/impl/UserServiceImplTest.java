package com.vaultpay.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.vaultpay.dto.ChangePasswordRequest;
import com.vaultpay.dto.UpdateProfileRequest;
import com.vaultpay.dto.UserProfileResponse;
import com.vaultpay.entity.Role;
import com.vaultpay.entity.User;
import com.vaultpay.entity.UserStatus;
import com.vaultpay.repository.UserRepository;
import com.vaultpay.service.WalletService;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private WalletService walletService;

    @InjectMocks
    private UserServiceImpl userService;

    private User existingUser;

    @BeforeEach
    void setUp() {
        existingUser = new User();
        existingUser.setId(10L);
        existingUser.setFullName("Priya Patel");
        existingUser.setEmail("priya@example.com");
        existingUser.setPhone("9998887776");
        existingUser.setPassword("$2a$10$oldHash");
        existingUser.setRole(Role.CUSTOMER);
        existingUser.setStatus(UserStatus.ACTIVE);
    }

    @Test
    void updateProfile_validInput_updatesNameAndPhone() {
        UpdateProfileRequest request = new UpdateProfileRequest();
        request.setFullName("  Priya Mehta ");
        request.setPhone(" 9123456789 ");

        when(userRepository.findById(10L)).thenReturn(Optional.of(existingUser));
        when(userRepository.existsByPhoneAndIdNot("9123456789", 10L)).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserProfileResponse updated = userService.updateProfile(10L, request);

        assertEquals("Priya Mehta", updated.getFullName());
        assertEquals("9123456789", updated.getPhone());
    }

    @Test
    void updateProfile_blankPhone_clearsPhone() {
        UpdateProfileRequest request = new UpdateProfileRequest();
        request.setFullName("Priya Patel");
        request.setPhone("   ");

        when(userRepository.findById(10L)).thenReturn(Optional.of(existingUser));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserProfileResponse updated = userService.updateProfile(10L, request);

        assertNull(updated.getPhone());
    }

    @Test
    void updateProfile_duplicatePhone_throwsException() {
        UpdateProfileRequest request = new UpdateProfileRequest();
        request.setFullName("Priya Patel");
        request.setPhone("8887776665");

        when(userRepository.findById(10L)).thenReturn(Optional.of(existingUser));
        when(userRepository.existsByPhoneAndIdNot("8887776665", 10L)).thenReturn(true);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> userService.updateProfile(10L, request));
        assertEquals("Phone number already registered", ex.getMessage());
    }

    @Test
    void changePassword_validCurrentAndMatchingConfirm_updatesHash() {
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setCurrentPassword("OldPass@123");
        request.setNewPassword("NewPass@123");
        request.setConfirmPassword("NewPass@123");

        when(userRepository.findById(10L)).thenReturn(Optional.of(existingUser));
        when(passwordEncoder.matches("OldPass@123", "$2a$10$oldHash")).thenReturn(true);
        when(passwordEncoder.encode("NewPass@123")).thenReturn("$2a$10$newHash");

        userService.changePassword(10L, request);

        assertEquals("$2a$10$newHash", existingUser.getPassword());
        verify(userRepository).save(existingUser);
    }

    @Test
    void changePassword_wrongCurrentPassword_throwsException() {
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setCurrentPassword("WrongPass");
        request.setNewPassword("NewPass@123");
        request.setConfirmPassword("NewPass@123");

        when(userRepository.findById(10L)).thenReturn(Optional.of(existingUser));
        when(passwordEncoder.matches("WrongPass", "$2a$10$oldHash")).thenReturn(false);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> userService.changePassword(10L, request));
        assertEquals("Current password is incorrect", ex.getMessage());
    }

    @Test
    void changePassword_mismatchConfirmPassword_throwsException() {
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setCurrentPassword("OldPass@123");
        request.setNewPassword("NewPass@123");
        request.setConfirmPassword("Different@123");

        when(userRepository.findById(10L)).thenReturn(Optional.of(existingUser));
        when(passwordEncoder.matches("OldPass@123", "$2a$10$oldHash")).thenReturn(true);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> userService.changePassword(10L, request));
        assertEquals("New password and confirm password do not match", ex.getMessage());
    }

    @Test
    void updateUserRole_changesRoleToAdmin() {
        when(userRepository.findById(10L)).thenReturn(Optional.of(existingUser));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserProfileResponse response = userService.updateUserRole(10L, Role.ADMIN);

        assertEquals("ADMIN", response.getRole());
    }

    @Test
    void updateUserStatus_blocksUser() {
        when(userRepository.findById(10L)).thenReturn(Optional.of(existingUser));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserProfileResponse response = userService.updateUserStatus(10L, UserStatus.BLOCKED);

        assertEquals("BLOCKED", response.getStatus());
    }
}
