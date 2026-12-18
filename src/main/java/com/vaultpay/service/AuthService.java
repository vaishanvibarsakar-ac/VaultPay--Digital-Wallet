package com.vaultpay.service;

import com.vaultpay.dto.AuthResponse;
import com.vaultpay.dto.LoginRequest;
import com.vaultpay.dto.RegisterRequest;

/**
 * Authentication service for registering users and issuing JWT tokens on login.
 */
public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);
}
