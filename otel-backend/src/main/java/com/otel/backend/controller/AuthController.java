package com.otel.backend.controller;

import com.otel.backend.dto.*;
import com.otel.backend.service.AuthService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse kayitOl(
            @Valid @RequestBody RegisterRequest request) {

        return authService.kayitOl(request);
    }

    @PostMapping("/login")
    public AuthResponse girisYap(
            @Valid @RequestBody LoginRequest request) {

        return authService.girisYap(request);
    }
}