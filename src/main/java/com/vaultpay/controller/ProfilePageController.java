package com.vaultpay.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.vaultpay.dto.ChangePasswordRequest;
import com.vaultpay.dto.UpdateProfileRequest;
import com.vaultpay.dto.UserProfileResponse;
import com.vaultpay.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * Thymeleaf MVC controller for customer profile viewing, personal details editing, and password updates.
 */
@Controller
@RequestMapping("/profile")
@RequiredArgsConstructor
public class ProfilePageController {

    private final UserService userService;

    @GetMapping
    public String showProfile(Authentication authentication, Model model) {
        UserProfileResponse profile = userService.getUserProfileByEmail(authentication.getName());
        populateProfileModel(model, profile, true, true);
        return "profile";
    }

    @PostMapping("/update")
    public String updateProfile(
            Authentication authentication,
            @Valid @ModelAttribute("updateProfileRequest") UpdateProfileRequest request,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes,
            Model model) {

        UserProfileResponse profile = userService.getUserProfileByEmail(authentication.getName());

        if (bindingResult.hasErrors()) {
            populateProfileModel(model, profile, false, true);
            return "profile";
        }

        try {
            userService.updateProfile(profile.getUserId(), request);
            redirectAttributes.addFlashAttribute("successMessage", "Profile updated successfully.");
            return "redirect:/profile";
        } catch (RuntimeException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            populateProfileModel(model, profile, false, true);
            return "profile";
        }
    }

    @PostMapping("/change-password")
    public String changePassword(
            Authentication authentication,
            @Valid @ModelAttribute("changePasswordRequest") ChangePasswordRequest request,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes,
            Model model) {

        UserProfileResponse profile = userService.getUserProfileByEmail(authentication.getName());

        if (bindingResult.hasErrors()) {
            populateProfileModel(model, profile, true, false);
            return "profile";
        }

        try {
            userService.changePassword(profile.getUserId(), request);
            redirectAttributes.addFlashAttribute("successMessage", "Password changed successfully.");
            return "redirect:/profile";
        } catch (RuntimeException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            populateProfileModel(model, profile, true, false);
            return "profile";
        }
    }

    private void populateProfileModel(
            Model model,
            UserProfileResponse profile,
            boolean resetProfileForm,
            boolean resetPasswordForm) {

        model.addAttribute("profile", profile);
        model.addAttribute("userId", profile.getUserId());

        if (resetProfileForm && !model.containsAttribute("updateProfileRequest")) {
            UpdateProfileRequest form = new UpdateProfileRequest();
            form.setFullName(profile.getFullName());
            form.setPhone(profile.getPhone());
            model.addAttribute("updateProfileRequest", form);
        }

        if (resetPasswordForm && !model.containsAttribute("changePasswordRequest")) {
            model.addAttribute("changePasswordRequest", new ChangePasswordRequest());
        }
    }
}
