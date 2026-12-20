package com.vaultpay.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.vaultpay.dto.AuthResponse;
import com.vaultpay.dto.LoginRequest;
import com.vaultpay.dto.RegisterRequest;
import com.vaultpay.entity.Role;
import com.vaultpay.security.JwtAuthenticationFilter;
import com.vaultpay.service.AuthService;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

/**
 * Thymeleaf MVC controller for login, registration, and logout pages using stateless JWT cookies.
 */
@Controller
public class AuthPageController {

    private final AuthService authService;
    private final long jwtExpirationSeconds;

    public AuthPageController(
            AuthService authService,
            @Value("${jwt.expiration-ms:86400000}") long jwtExpirationMs) {
        this.authService = authService;
        this.jwtExpirationSeconds = jwtExpirationMs / 1000L;
    }

    @GetMapping("/login")
    public String showLoginPage(
            @RequestParam(value = "logout", required = false) String logout,
            @RequestParam(value = "registered", required = false) String registered,
            @RequestParam(value = "error", required = false) String error,
            Model model) {

        if (!model.containsAttribute("loginRequest")) {
            model.addAttribute("loginRequest", new LoginRequest());
        }
        if (logout != null) {
            model.addAttribute("successMessage", "You have been logged out.");
        }
        if (registered != null && !model.containsAttribute("successMessage")) {
            model.addAttribute("successMessage", "Registration successful! Please log in.");
        }
        if ("access-denied".equals(error)) {
            model.addAttribute("errorMessage", "You are not allowed to access that page. Please log in with the correct account.");
        }
        return "auth/login";
    }

    @PostMapping("/login")
    public String processLogin(
            @Valid @ModelAttribute("loginRequest") LoginRequest request,
            BindingResult bindingResult,
            HttpServletResponse response,
            Model model) {

        if (bindingResult.hasErrors()) {
            return "auth/login";
        }

        try {
            AuthResponse authResponse = authService.login(request);
            addTokenCookie(response, authResponse.getToken(), jwtExpirationSeconds);

            if (Role.ADMIN.name().equals(authResponse.getRole())) {
                return "redirect:/admin/dashboard";
            }
            return "redirect:/wallet/dashboard/" + authResponse.getUserId();
        } catch (RuntimeException ex) {
            model.addAttribute("errorMessage", "Invalid email or password.");
            return "auth/login";
        }
    }

    @GetMapping("/register")
    public String showRegisterPage(Model model) {
        if (!model.containsAttribute("registerRequest")) {
            model.addAttribute("registerRequest", new RegisterRequest());
        }
        return "auth/register";
    }

    @PostMapping("/register")
    public String processRegister(
            @Valid @ModelAttribute("registerRequest") RegisterRequest request,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes,
            Model model) {

        if (bindingResult.hasErrors()) {
            return "auth/register";
        }

        try {
            authService.register(request);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Registration successful! Please log in.");
            return "redirect:/login?registered";
        } catch (RuntimeException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "auth/register";
        }
    }

    @RequestMapping("/logout")
    public String logout(HttpServletResponse response) {
        addTokenCookie(response, "", 0);
        SecurityContextHolder.clearContext();
        return "redirect:/login?logout";
    }

    private void addTokenCookie(HttpServletResponse response, String token, long maxAgeSeconds) {
        ResponseCookie cookie = ResponseCookie.from(JwtAuthenticationFilter.TOKEN_COOKIE_NAME, token)
                .httpOnly(true)
                .path("/")
                .maxAge(maxAgeSeconds)
                .sameSite("Lax")
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }
}
