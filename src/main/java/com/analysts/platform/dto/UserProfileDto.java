package com.analysts.platform.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.OffsetDateTime;
import java.util.UUID;

public record UserProfileDto(
        @JsonProperty("id") UUID id,
        @JsonProperty("username") String username,
        @JsonProperty("email") String email,
        @JsonProperty("totalScore") int totalScore,
        @JsonProperty("trainersStarted") int trainersStarted,
        @JsonProperty("tasksCompleted") int tasksCompleted,
        @JsonProperty("createdAt") OffsetDateTime createdAt
) {}
