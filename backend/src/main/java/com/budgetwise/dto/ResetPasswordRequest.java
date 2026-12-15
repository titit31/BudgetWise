package com.budgetwise.dto;
import jakarta.validation.constraints.*;
public record ResetPasswordRequest(
    @NotBlank @Pattern(regexp = "[A-Za-z0-9_-]{43}", message = "Invalid reset link") String token,
    @NotBlank @Size(min = 8, max = 72) String newPassword,
    @NotBlank @Size(max = 72) String confirmPassword) {}
