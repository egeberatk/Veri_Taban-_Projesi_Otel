package com.otel.backend.dto;

import jakarta.validation.constraints.*;

public record RegisterRequest(

    @NotBlank
    @Size(max = 45)
    String ad,

    @NotBlank
    @Size(max = 45)
    String soyad,

    @NotBlank
    @Email
    @Size(max = 100)
    String email,

    @NotBlank
    @Size(min = 8, max = 72)
    String sifre,

    @Size(max = 20)
    String telefon

) {}