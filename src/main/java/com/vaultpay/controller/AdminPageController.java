package com.vaultpay.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.vaultpay.entity.Role;
import com.vaultpay.entity.UserStatus;
import com.vaultpay.service.UserService;

import lombok.RequiredArgsConstructor;

/**
 * Thymeleaf MVC controller for admin user role and account status management.
 */
@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminPageController {

    private final UserService userService;

    @GetMapping({"/dashboard", "/users"})
    public String showUsersDashboard(Model model) {
        model.addAttribute("users", userService.getAllUserProfiles());
        model.addAttribute("roles", Role.values());
        model.addAttribute("statuses", UserStatus.values());
        return "admin/users";
    }

    @PostMapping("/users/{userId}/role")
    public String updateUserRole(
            @PathVariable Long userId,
            @RequestParam Role role,
            RedirectAttributes redirectAttributes) {
        try {
            userService.updateUserRole(userId, role);
            redirectAttributes.addFlashAttribute("successMessage", "User role updated successfully.");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/users/{userId}/status")
    public String updateUserStatus(
            @PathVariable Long userId,
            @RequestParam UserStatus status,
            RedirectAttributes redirectAttributes) {
        try {
            userService.updateUserStatus(userId, status);
            redirectAttributes.addFlashAttribute("successMessage", "User status updated successfully.");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/dashboard";
    }
}
