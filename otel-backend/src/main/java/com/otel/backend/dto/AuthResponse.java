package com.otel.backend.dto;

public record AuthResponse(
    String token,
    Integer kullaniciId,
    String email,
    String rol
) {}