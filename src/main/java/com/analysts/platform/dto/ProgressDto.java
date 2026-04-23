package com.analysts.platform.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.OffsetDateTime;
import java.util.UUID;

public record ProgressDto(
        @JsonProperty("trainerId") UUID trainerId,
        @JsonProperty("trainerTitle") String trainerTitle,
        @JsonProperty("totalScore") int totalScore,
        @JsonProperty("maxPossibleScore") int maxPossibleScore,
        @JsonProperty("tasksCompleted") int tasksCompleted,
        @JsonProperty("totalTasks") int totalTasks,
        @JsonProperty("percentage") int percentage,
        @JsonProperty("lastActivity") OffsetDateTime lastActivity
) {}
