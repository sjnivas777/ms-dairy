package com.msdairy.dto;

import lombok.*;

public class AuthDtos {
    @Data @NoArgsConstructor @AllArgsConstructor
    public static class RegisterRequest {
        private String fullName;
        private String email;
        private String phone;
        private String password;
        private String confirmPassword;
        private String address;
    }
    @Data @NoArgsConstructor @AllArgsConstructor
    public static class LoginRequest {
        private String emailOrPhone;
        private String password;
    }
    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class AuthResponse {
        private String token;
        private String role;
        private Long userId;
        private String fullName;
        private String email;
    }
    @Data @NoArgsConstructor @AllArgsConstructor
    public static class ForgotPasswordRequest { private String email; }
    @Data @NoArgsConstructor @AllArgsConstructor
    public static class ResetPasswordRequest { private String email; private String token; private String newPassword; }
    @Data @NoArgsConstructor @AllArgsConstructor
    public static class ChangePasswordRequest { private String oldPassword; private String newPassword; }
}
