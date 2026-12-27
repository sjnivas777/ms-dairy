package com.msdairy.controller;

import com.msdairy.dto.AuthDtos;
import com.msdairy.exception.ApiException;
import com.msdairy.security.JwtUtil;
import com.msdairy.security.LoginRateLimiter;
import com.msdairy.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    private final JwtUtil jwtUtil;
    private final LoginRateLimiter rateLimiter;

    public AuthController(AuthService authService, JwtUtil jwtUtil, LoginRateLimiter rateLimiter) {
        this.authService = authService;
        this.jwtUtil = jwtUtil;
        this.rateLimiter = rateLimiter;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody AuthDtos.RegisterRequest req) {
        return ResponseEntity.ok(authService.register(req));
    }

    @PostMapping("/login")
    public ResponseEntity<?> customerLogin(@Valid @RequestBody AuthDtos.LoginRequest req, HttpServletRequest request) {
        return loginWithRateLimit(req, "ROLE_CUSTOMER", request);
    }

    @PostMapping("/admin/login")
    public ResponseEntity<?> adminLogin(@Valid @RequestBody AuthDtos.LoginRequest req, HttpServletRequest request) {
        return loginWithRateLimit(req, "ROLE_ADMIN", request);
    }

    private ResponseEntity<?> loginWithRateLimit(AuthDtos.LoginRequest req, String role, HttpServletRequest request) {
        String ip = clientIp(request);
        String key = role + "|" + ip + "|" + (req.getEmailOrPhone() == null ? "" : req.getEmailOrPhone().toLowerCase());
        rateLimiter.check(key);
        try {
            AuthDtos.AuthResponse res = authService.login(req, role);
            rateLimiter.onSuccess(key);
            return ResponseEntity.ok(res);
        } catch (ApiException ex) {
            if (ex.getStatus() == 401 || ex.getStatus() == 403) rateLimiter.onFailure(key);
            throw ex;
        }
    }

    private String clientIp(HttpServletRequest request) {
        String fwd = request.getHeader("X-Forwarded-For");
        if (fwd != null && !fwd.isBlank()) return fwd.split(",")[0].trim();
        return request.getRemoteAddr();
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgot(@RequestBody AuthDtos.ForgotPasswordRequest req) {
        authService.forgotPassword(req);
        return ResponseEntity.ok(Map.of("success", true, "message", "If email exists, reset link sent."));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> reset(@RequestBody AuthDtos.ResetPasswordRequest req) {
        authService.resetPassword(req);
        return ResponseEntity.ok(Map.of("success", true, "message", "Password reset successful."));
    }
}
