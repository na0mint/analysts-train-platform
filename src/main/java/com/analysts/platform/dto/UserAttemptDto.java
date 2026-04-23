package com.analysts.platform.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.OffsetDateTime;
import java.util.UUID;

public record UserAttemptDto(
        @JsonProperty("attemptId") UUID attemptId,
        @JsonProperty("taskId") UUID taskId,
        @JsonProperty("taskTitle") String taskTitle,
        @JsonProperty("taskType") String taskType,
        @JsonProperty("trainerId") UUID trainerId,
        @JsonProperty("trainerTitle") String trainerTitle,
        @JsonProperty("score") int score,
        @JsonProperty("maxScore") int maxScore,
        @JsonProperty("percentage") int percentage,
        @JsonProperty("submittedAt") OffsetDateTime submittedAt
) {}
