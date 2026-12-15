package com.budgetwise.controller;

import com.budgetwise.dto.*;
import com.budgetwise.service.AuthService;
import com.budgetwise.service.AccountManagementService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
@PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
public class UserController {
    private final AuthService authService;
    private final AccountManagementService accounts;
    public UserController(AuthService authService, AccountManagementService accounts) {
        this.authService = authService; this.accounts = accounts;
    }
    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<UserResponse>> getProfile(Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.success("Profile retrieved successfully.", authService.getCurrentUser(authentication)));
    }
    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<UserResponse>> updateProfile(Authentication authentication, @Valid @RequestBody ProfileUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Profile updated successfully.", accounts.updateProfile(authentication, request)));
    }
    @PostMapping("/change-password")
    public ResponseEntity<ApiResponse<Void>> changePassword(Authentication authentication, @Valid @RequestBody ChangePasswordRequest request, HttpServletRequest http) {
        accounts.changePassword(authentication, request);
        HttpSession session = http.getSession(false);
        if (session != null) session.invalidate();
        SecurityContextHolder.clearContext();
        return ResponseEntity.ok(ApiResponse.success("Password changed successfully. Please sign in again."));
    }
}
