package com.vaultpay.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.vaultpay.entity.Role;
import com.vaultpay.entity.User;
import com.vaultpay.entity.UserStatus;
import com.vaultpay.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Component
@Profile("admin-setup")
@RequiredArgsConstructor
public class AdminSetupRunner implements ApplicationRunner {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	@Value("${vaultpay.admin.email:}")
	private String email;

	@Value("${vaultpay.admin.password:}")
	private String password;

	@Value("${vaultpay.admin.full-name:VaultPay Administrator}")
	private String fullName;

	@Value("${vaultpay.admin.phone:}")
	private String phone;

	@Override
	public void run(ApplicationArguments args) {
		String normalizedEmail = email == null ? "" : email.trim().toLowerCase();
		String normalizedPhone = phone == null ? "" : phone.trim();

		if (normalizedEmail.isBlank()) {
			throw new IllegalArgumentException("VAULTPAY_ADMIN_EMAIL is required");
		}
		if (password == null || password.isBlank()) {
			throw new IllegalArgumentException("VAULTPAY_ADMIN_PASSWORD is required");
		}
		if (normalizedPhone.isBlank()) {
			throw new IllegalArgumentException("VAULTPAY_ADMIN_PHONE is required");
		}

		var existingUser = userRepository.findByEmail(normalizedEmail);
		if (existingUser.isPresent()) {
			System.out.println("Admin account already exists: " + normalizedEmail);
		} else {
			if (userRepository.existsByPhone(normalizedPhone)) {
				throw new IllegalArgumentException("The admin phone number is already registered");
			}

			User admin = new User();
			admin.setFullName(fullName);
			admin.setEmail(normalizedEmail);
			admin.setPhone(normalizedPhone);
			admin.setPassword(passwordEncoder.encode(password));
			admin.setRole(Role.ADMIN);
			admin.setStatus(UserStatus.ACTIVE);
			userRepository.save(admin);
			System.out.println("Admin account created: " + normalizedEmail);
		}
	}
}
