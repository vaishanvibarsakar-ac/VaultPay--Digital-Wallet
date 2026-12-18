package com.vaultpay.controller;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.vaultpay.config.SecurityConfig;
import com.vaultpay.dto.AuthResponse;
import com.vaultpay.dto.UserProfileResponse;
import com.vaultpay.entity.Role;
import com.vaultpay.entity.UserStatus;
import com.vaultpay.security.CustomUserDetailsService;
import com.vaultpay.security.JwtAuthenticationFilter;
import com.vaultpay.security.JwtService;
import com.vaultpay.service.AuthService;
import com.vaultpay.service.UserService;

@WebMvcTest(controllers = {
        AuthPageController.class,
        AuthController.class,
        ProfilePageController.class,
        AdminPageController.class,
        UserRestController.class
})
@Import({SecurityConfig.class, JwtAuthenticationFilter.class})
class AuthAndSecurityWebTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void registerPage_invalidInput_showsValidationErrorsOnForm() throws Exception {
        mockMvc.perform(post("/register")
                        .param("fullName", "")
                        .param("email", "not-an-email")
                        .param("password", "short"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/register"))
                .andExpect(model().attributeHasFieldErrors("registerRequest", "fullName", "email", "password"));
    }

    @Test
    void loginPage_validCustomer_setsJwtCookieAndRedirectsToWallet() throws Exception {
        AuthResponse authResponse = AuthResponse.builder()
                .token("jwt-customer-token")
                .tokenType("Bearer")
                .userId(7L)
                .fullName("Customer One")
                .email("cust@example.com")
                .role("CUSTOMER")
                .status("ACTIVE")
                .build();

        when(authService.login(any())).thenReturn(authResponse);

        mockMvc.perform(post("/login")
                        .param("email", "cust@example.com")
                        .param("password", "Secret@123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("VAULTPAY_TOKEN=jwt-customer-token")))
                .andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("HttpOnly")))
                .andExpect(redirectedUrl("/wallet/dashboard/7"));
    }

    @Test
    void logout_clearsJwtCookieAndRedirectsToLogin() throws Exception {
        mockMvc.perform(get("/logout"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("Max-Age=0")))
                .andExpect(redirectedUrl("/login?logout"));
    }

    @Test
    void adminEndpoints_blockedForUnauthenticatedAndCustomer_allowedForAdmin() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        mockMvc.perform(get("/admin/dashboard").with(user("cust@example.com").roles("CUSTOMER")))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/admin/users"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/admin/users").with(user("cust@example.com").roles("CUSTOMER")))
                .andExpect(status().isForbidden());

        when(userService.getAllUserProfiles()).thenReturn(List.of());

        mockMvc.perform(get("/api/admin/users").with(user("admin@example.com").roles("ADMIN")))
                .andExpect(status().isOk());

        UserProfileResponse promoted = UserProfileResponse.builder()
                .userId(7L)
                .role("ADMIN")
                .status("ACTIVE")
                .build();
        when(userService.updateUserRole(7L, Role.ADMIN)).thenReturn(promoted);

        mockMvc.perform(patch("/api/admin/users/7/role")
                        .param("role", "ADMIN")
                        .with(user("admin@example.com").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMIN"));

        UserProfileResponse blocked = UserProfileResponse.builder()
                .userId(7L)
                .role("CUSTOMER")
                .status("BLOCKED")
                .build();
        when(userService.updateUserStatus(7L, UserStatus.BLOCKED)).thenReturn(blocked);

        mockMvc.perform(patch("/api/admin/users/7/status")
                        .param("status", "BLOCKED")
                        .with(user("admin@example.com").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("BLOCKED"));
    }

    @Test
    void profileRestApi_invalidInput_returnsValidationErrors() throws Exception {
        mockMvc.perform(put("/api/users/me")
                        .with(user("cust@example.com").roles("CUSTOMER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"\",\"phone\":\"12345678901234567890\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fullName").exists())
                .andExpect(jsonPath("$.phone").exists());

        mockMvc.perform(put("/api/users/me/password")
                        .with(user("cust@example.com").roles("CUSTOMER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\":\"\",\"newPassword\":\"short\",\"confirmPassword\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.currentPassword").exists())
                .andExpect(jsonPath("$.newPassword").exists())
                .andExpect(jsonPath("$.confirmPassword").exists());
    }
}
