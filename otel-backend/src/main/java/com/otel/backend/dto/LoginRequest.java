package com.otel.backend.dto;

import jakarta.validation.constraints.*;

public record LoginRequest(

    @NotBlank
    @Email
    @Size(max = 255)
    String email,

    @NotBlank
    String sifre

) {}