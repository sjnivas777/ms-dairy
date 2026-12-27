package com.msdairy.service;

import com.msdairy.dto.AuthDtos;
import com.msdairy.entity.Role;
import com.msdairy.entity.User;
import com.msdairy.repository.RoleRepository;
import com.msdairy.repository.UserRepository;
import com.msdairy.security.JwtUtil;
import com.msdairy.exception.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    /** Only this email is allowed to use the private admin portal. */
    @Value("${app.admin.email:admin@msdairy.com}")
    private String authorizedAdminEmail;

    public AuthService(UserRepository userRepository, RoleRepository roleRepository,
                       PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public AuthDtos.AuthResponse register(AuthDtos.RegisterRequest req) {
        if (req.getPassword() == null || !req.getPassword().equals(req.getConfirmPassword())) {
            throw new ApiException("Passwords do not match");
        }
        if (userRepository.existsByEmail(req.getEmail())) throw new ApiException("Email already registered");
        if (userRepository.existsByPhone(req.getPhone())) throw new ApiException("Phone already registered");
        Role role = roleRepository.findByName("ROLE_CUSTOMER").orElseThrow(() -> new ApiException("Role missing"));
        User u = User.builder()
                .fullName(req.getFullName())
                .email(req.getEmail())
                .phone(req.getPhone())
                .password(passwordEncoder.encode(req.getPassword()))
                .address(req.getAddress())
                .role(role)
                .blocked(false)
                .build();
        userRepository.save(u);
        String token = jwtUtil.generateToken(u.getEmail(), "ROLE_CUSTOMER");
        return AuthDtos.AuthResponse.builder().token(token).role("ROLE_CUSTOMER")
                .userId(u.getId()).fullName(u.getFullName()).email(u.getEmail()).build();
    }

    public AuthDtos.AuthResponse login(AuthDtos.LoginRequest req, String expectedRole) {
        User u = userRepository.findByEmailOrPhone(req.getEmailOrPhone(), req.getEmailOrPhone())
                .orElseThrow(() -> new ApiException("Invalid credentials", 401));
        if (!passwordEncoder.matches(req.getPassword(), u.getPassword())) throw new ApiException("Invalid credentials", 401);
        if (u.isBlocked()) throw new ApiException("Your account is blocked", 403);
        String roleName = u.getRole().getName();
        if (!roleName.equals(expectedRole)) throw new ApiException("Invalid login for this portal", 403);
        // Private admin portal: only the authorized admin account may log in.
        if ("ROLE_ADMIN".equals(expectedRole) && !u.getEmail().equalsIgnoreCase(authorizedAdminEmail)) {
            throw new ApiException("Invalid credentials", 401);
        }
        String token = jwtUtil.generateToken(u.getEmail(), roleName);
        return AuthDtos.AuthResponse.builder().token(token).role(roleName)
                .userId(u.getId()).fullName(u.getFullName()).email(u.getEmail()).build();
    }

    public void forgotPassword(AuthDtos.ForgotPasswordRequest req) {
        userRepository.findByEmail(req.getEmail()).ifPresent(u -> {
            String token = UUID.randomUUID().toString();
            u.setResetToken(token);
            u.setResetTokenExpiry(LocalDateTime.now().plusHours(2));
            userRepository.save(u);
            // Email sending optional; token logged for dev
            System.out.println("PASSWORD RESET TOKEN for " + req.getEmail() + " = " + token);
        });
    }

    public void resetPassword(AuthDtos.ResetPasswordRequest req) {
        User u = userRepository.findByEmail(req.getEmail()).orElseThrow(() -> new ApiException("User not found"));
        if (u.getResetToken() == null || !u.getResetToken().equals(req.getToken())) throw new ApiException("Invalid token");
        if (u.getResetTokenExpiry() == null || u.getResetTokenExpiry().isBefore(LocalDateTime.now())) throw new ApiException("Token expired");
        u.setPassword(passwordEncoder.encode(req.getNewPassword()));
        u.setResetToken(null);
        u.setResetTokenExpiry(null);
        userRepository.save(u);
    }
}
