package com.analysts.platform.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.OffsetDateTime;
import java.util.UUID;

public record AttemptResultDto(
        @JsonProperty("attemptId") UUID attemptId,
        @JsonProperty("taskId") UUID taskId,
        @JsonProperty("score") int score,
        @JsonProperty("maxScore") int maxScore,
        @JsonProperty("isCorrect") boolean isCorrect,
        @JsonProperty("feedback") String feedback,
        @JsonProperty("percentage") int percentage,
        @JsonProperty("submittedAt") OffsetDateTime submittedAt
) {}
