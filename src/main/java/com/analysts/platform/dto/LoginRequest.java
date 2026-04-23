package com.analysts.platform.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @JsonProperty("email") @NotBlank(message = "Email обязателен") String email,
        @JsonProperty("password") @NotBlank(message = "Пароль обязателен") String password
) {}
