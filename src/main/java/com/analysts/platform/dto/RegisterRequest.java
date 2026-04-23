package com.analysts.platform.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @JsonProperty("username") @NotBlank(message = "Имя пользователя обязательно") String username,
        @JsonProperty("email") @NotBlank(message = "Email обязателен") @Email(message = "Некорректный формат email") String email,
        @JsonProperty("password") @NotBlank(message = "Пароль обязателен") @Size(min = 6, message = "Пароль должен содержать минимум 6 символов") String password
) {}
