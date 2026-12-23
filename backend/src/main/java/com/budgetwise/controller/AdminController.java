package com.budgetwise.controller;

import com.budgetwise.dto.AdminDashboardResponse;
import com.budgetwise.dto.ApiResponse;
import com.budgetwise.dto.UserResponse;
import com.budgetwise.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.data.domain.Page;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserService userService;

    public AdminController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "") String search) {
        Page<UserResponse> users = userService.getAllUsers(page, size, search);
        return ResponseEntity.ok()
                .header("X-Total-Count", Long.toString(users.getTotalElements()))
                .header("X-Total-Pages", Integer.toString(users.getTotalPages()))
                .body(ApiResponse.success("Registered user page retrieved.", users.getContent()));
    }

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<AdminDashboardResponse>> getStats(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "") String search) {
        AdminDashboardResponse stats = userService.getAdminDashboardStats(page, size, search);
        return ResponseEntity.ok(ApiResponse.success("Admin dashboard statistics retrieved.", stats));
    }
}
