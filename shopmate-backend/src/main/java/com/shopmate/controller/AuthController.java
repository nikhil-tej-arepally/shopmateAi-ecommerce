package com.shopmate.controller;

import com.shopmate.dto.*;
import com.shopmate.service.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import com.shopmate.security.AuthUser;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService service;

    public AuthController(AuthService service) {
        this.service = service;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return service.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return service.login(request);
    }

    @GetMapping("/me")
    public UserResponse me(@AuthenticationPrincipal AuthUser user) {
        return service.me(user.id());
    }

    @PutMapping("/me")
    public UserResponse update(@AuthenticationPrincipal AuthUser user,
                               @Valid @RequestBody ProfileUpdateRequest request) {
        return service.updateProfile(user.id(), request);
    }
}
