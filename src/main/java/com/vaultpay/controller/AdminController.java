package com.vaultpay.controller;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.vaultpay.dto.AdminUserListItem;
import com.vaultpay.dto.PageResponseDTO;
import com.vaultpay.entity.UserStatus;
import com.vaultpay.service.AdminService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

	private final AdminService adminService;
	
	@GetMapping("/dashboard")
	public String dashboard(Model model) {
		model.addAttribute("stats", adminService.getDashboardStats());
		return "admin/dashboard";
	}
	
	@GetMapping("/users")
	public String listUsers(
			@RequestParam(required = false) String search,
			@RequestParam(required = false) UserStatus status,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size,
			Model model
			) {
		
		int safePage = Math.max(page, 0);
		int safeSize = Math.min(Math.max(size, 1), 100);
		
		Pageable pageable = PageRequest.of(
                safePage,
                safeSize,
                Sort.by(Sort.Direction.DESC, "createdAt")
                        .and(Sort.by(Sort.Direction.DESC, "id")));
		
		PageResponseDTO<AdminUserListItem> result = adminService.getUsers(search, status, pageable);
		
		model.addAttribute("users", result.content());
		model.addAttribute("currentPage", result.page());
        model.addAttribute("pageSize", result.size());
        model.addAttribute("totalElements", result.totalElements());
        model.addAttribute("totalPages", result.totalPages());
        model.addAttribute("lastPage", result.last());
        model.addAttribute("search", search);
        model.addAttribute("status", status);
        model.addAttribute("statuses", UserStatus.values());
		
		return "admin/users";
	}
	
}
