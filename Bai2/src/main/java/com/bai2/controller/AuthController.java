package com.bai2.controller;

import com.bai2.dto.LoginRequest;
import com.bai2.dto.LoginResponse;
import com.bai2.dto.RefreshRequest;
import com.bai2.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/gallery/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/refresh")
    public LoginResponse refresh(@RequestBody RefreshRequest request) {
        return authService.refresh(request);
    }

    @PostMapping("/logout")
    public String logout(Authentication authentication) {
        authService.logout(authentication.getName());

        return "Logout success";
    }
}