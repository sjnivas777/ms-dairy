package com.msdairy.controller;

import com.msdairy.dto.AuthDtos;
import com.msdairy.dto.Dtos;
import com.msdairy.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customer")
public class ProfileController {
    private final UserService userService;
    public ProfileController(UserService userService) { this.userService = userService; }

    @GetMapping("/profile")
    public ResponseEntity<Dtos.CustomerDto> profile(Authentication auth) { return ResponseEntity.ok(userService.profile(auth.getName())); }

    @PutMapping("/profile")
    public ResponseEntity<Dtos.CustomerDto> updateProfile(Authentication auth, @RequestBody Dtos.ProfileUpdateRequest req) {
        return ResponseEntity.ok(userService.updateProfile(auth.getName(), req));
    }

    @PutMapping("/change-password")
    public ResponseEntity<?> changePassword(Authentication auth, @RequestBody AuthDtos.ChangePasswordRequest req) {
        userService.changePassword(auth.getName(), req);
        return ResponseEntity.ok(java.util.Map.of("success", true));
    }
}
