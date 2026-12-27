package com.msdairy.service;

import com.msdairy.dto.AuthDtos;
import com.msdairy.dto.Dtos;
import com.msdairy.entity.User;
import com.msdairy.repository.UserRepository;
import com.msdairy.exception.ApiException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Dtos.CustomerDto profile(String email) {
        User u = userRepository.findByEmail(email).orElseThrow(() -> new ApiException("User not found"));
        return toDto(u);
    }

    public Dtos.CustomerDto updateProfile(String email, Dtos.ProfileUpdateRequest req) {
        User u = userRepository.findByEmail(email).orElseThrow(() -> new ApiException("User not found"));
        if (req.getFullName() != null && !req.getFullName().isBlank()) u.setFullName(req.getFullName());
        if (req.getPhone() != null && !req.getPhone().isBlank()) {
            if (userRepository.existsByPhone(req.getPhone()) && !req.getPhone().equals(u.getPhone()))
                throw new ApiException("Phone already in use");
            u.setPhone(req.getPhone());
        }
        if (req.getAddress() != null) u.setAddress(req.getAddress());
        userRepository.save(u);
        return toDto(u);
    }

    public void changePassword(String email, AuthDtos.ChangePasswordRequest req) {
        User u = userRepository.findByEmail(email).orElseThrow(() -> new ApiException("User not found"));
        if (!passwordEncoder.matches(req.getOldPassword(), u.getPassword())) throw new ApiException("Old password incorrect");
        u.setPassword(passwordEncoder.encode(req.getNewPassword()));
        userRepository.save(u);
    }

    public List<Dtos.CustomerDto> listCustomers() {
        return userRepository.findByRole_Name("ROLE_CUSTOMER").stream().map(this::toDto).collect(Collectors.toList());
    }

    public Dtos.CustomerDto getCustomer(Long id) {
        User u = userRepository.findById(id).orElseThrow(() -> new ApiException("Customer not found", 404));
        return toDto(u);
    }

    public Dtos.CustomerDto setBlocked(Long id, boolean blocked) {
        User u = userRepository.findById(id).orElseThrow(() -> new ApiException("Customer not found", 404));
        u.setBlocked(blocked);
        userRepository.save(u);
        return toDto(u);
    }

    private Dtos.CustomerDto toDto(User u) {
        long orders = 0; // could query; keep simple
        return Dtos.CustomerDto.builder()
                .id(u.getId()).fullName(u.getFullName()).email(u.getEmail()).phone(u.getPhone())
                .address(u.getAddress()).blocked(u.isBlocked()).createdAt(u.getCreatedAt()).orderCount(orders).build();
    }
}
