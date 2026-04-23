package com.analysts.platform.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Task {
    private UUID id;
    private UUID trainerId;
    private String title;
    private String description;
    private TaskType taskType;
    private String contentJson;
    private int maxScore;
    private int position;
    private OffsetDateTime createdAt;
}
