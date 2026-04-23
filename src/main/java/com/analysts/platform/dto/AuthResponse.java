package com.analysts.platform.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.UUID;

public record AuthResponse(
        @JsonProperty("token") String token,
        @JsonProperty("userId") UUID userId,
        @JsonProperty("username") String username
) {}
