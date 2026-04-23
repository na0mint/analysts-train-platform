package com.analysts.platform.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record TrainerDetailDto(
        @JsonProperty("id") UUID id,
        @JsonProperty("title") String title,
        @JsonProperty("description") String description,
        @JsonProperty("category") String category,
        @JsonProperty("difficulty") String difficulty,
        @JsonProperty("taskCount") int taskCount,
        @JsonProperty("createdAt") OffsetDateTime createdAt,
        @JsonProperty("tasks") List<TaskDto> tasks
) {}
