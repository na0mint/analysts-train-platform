package com.analysts.platform.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.UUID;

public record TaskDto(
        @JsonProperty("id") UUID id,
        @JsonProperty("trainerId") UUID trainerId,
        @JsonProperty("title") String title,
        @JsonProperty("description") String description,
        @JsonProperty("taskType") String taskType,
        @JsonProperty("content") Object content,
        @JsonProperty("maxScore") int maxScore,
        @JsonProperty("position") int position
) {}
