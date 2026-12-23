package com.budgetwise.controller;

import com.budgetwise.dto.*;
import com.budgetwise.service.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.MailException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class PasswordRecoveryController {
    private final AccountManagementService accounts;
    private final PasswordRecoveryMail mail;
    private final RecoveryRateLimiter limiter;
    public PasswordRecoveryController(AccountManagementService accounts, PasswordRecoveryMail mail, RecoveryRateLimiter limiter) {
        this.accounts = accounts; this.mail = mail; this.limiter = limiter;
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<Void>> forgot(@Valid @RequestBody ForgotPasswordRequest request, HttpServletRequest http) {
        if (limiter.allow("forgot:" + http.getRemoteAddr())) {
            AccountManagementService.RecoveryMessage recovery = accounts.issueReset(request.email());
            if (recovery != null) {
                try { mail.send(recovery.email(), recovery.token()); }
                catch (MailException e) {
                    // Do not log recipient, token, or SMTP exception content.
                    LoggerFactory.getLogger(getClass()).warn("Password recovery email delivery failed; check SMTP configuration.");
                }
            }
        }
        return ResponseEntity.ok(ApiResponse.success("If an eligible account exists, a reset link will be sent when email delivery is available. Check your inbox and spam folder. If nothing arrives, retry later or contact the administrator. Google-only accounts must recover through Google."));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<Void>> reset(@Valid @RequestBody ResetPasswordRequest request, HttpServletRequest http) {
        if (!limiter.allow("reset:" + http.getRemoteAddr())) {
            return ResponseEntity.status(429).body(ApiResponse.error("Too many attempts. Try again later."));
        }
        accounts.resetPassword(request);
        return ResponseEntity.ok(ApiResponse.success("Password reset successfully. Sign in with your new password."));
    }
}
