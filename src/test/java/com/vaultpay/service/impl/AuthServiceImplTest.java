package com.vaultpay.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.vaultpay.dto.AuthResponse;
import com.vaultpay.dto.LoginRequest;
import com.vaultpay.dto.RegisterRequest;
import com.vaultpay.entity.Role;
import com.vaultpay.entity.User;
import com.vaultpay.entity.UserStatus;
import com.vaultpay.repository.UserRepository;
import com.vaultpay.security.JwtService;
import com.vaultpay.service.WalletService;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private WalletService walletService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthServiceImpl authService;

    @Test
    void register_createsCustomerWalletAndReturnsJwt() {
        RegisterRequest request = new RegisterRequest();
        request.setFullName("  Aarav Sharma  ");
        request.setEmail("Aarav@Example.COM");
        request.setPhone(" 9876543210 ");
        request.setPassword("Secret@123");

        when(userRepository.existsByEmail("aarav@example.com")).thenReturn(false);
        when(userRepository.existsByPhone("9876543210")).thenReturn(false);
        when(passwordEncoder.encode("Secret@123")).thenReturn("$2a$10$encoded");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User saved = invocation.getArgument(0);
            saved.setId(1L);
            return saved;
        });
        when(jwtService.generateToken(any(User.class))).thenReturn("jwt-token-123");

        AuthResponse response = authService.register(request);

        assertEquals("jwt-token-123", response.getToken());
        assertEquals("Bearer", response.getTokenType());
        assertEquals(1L, response.getUserId());
        assertEquals("aarav@example.com", response.getEmail());
        assertEquals("CUSTOMER", response.getRole());
        assertEquals("ACTIVE", response.getStatus());
        verify(walletService).createWallet(1L);
    }

    @Test
    void register_duplicateEmail_throwsException() {
        RegisterRequest request = new RegisterRequest();
        request.setFullName("Test User");
        request.setEmail("dup@example.com");
        request.setPassword("Secret@123");

        when(userRepository.existsByEmail("dup@example.com")).thenReturn(true);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> authService.register(request));
        assertEquals("Email already registered", ex.getMessage());
    }

    @Test
    void register_duplicatePhone_throwsException() {
        RegisterRequest request = new RegisterRequest();
        request.setFullName("Test User");
        request.setEmail("new@example.com");
        request.setPhone("9876543210");
        request.setPassword("Secret@123");

        when(userRepository.existsByEmail("new@example.com")).thenReturn(false);
        when(userRepository.existsByPhone("9876543210")).thenReturn(true);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> authService.register(request));
        assertEquals("Phone number already registered", ex.getMessage());
    }

    @Test
    void login_validCredentials_authenticatesAndReturnsJwt() {
        LoginRequest request = new LoginRequest();
        request.setEmail("User@Example.com");
        request.setPassword("Secret@123");

        User user = new User();
        user.setId(5L);
        user.setFullName("User One");
        user.setEmail("user@example.com");
        user.setRole(Role.CUSTOMER);
        user.setStatus(UserStatus.ACTIVE);

        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(jwtService.generateToken(user)).thenReturn("jwt-login-token");

        AuthResponse response = authService.login(request);

        verify(authenticationManager).authenticate(
                new UsernamePasswordAuthenticationToken("user@example.com", "Secret@123"));
        assertEquals("jwt-login-token", response.getToken());
        assertEquals(5L, response.getUserId());
    }
}
