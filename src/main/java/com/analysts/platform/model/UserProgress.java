package com.analysts.platform.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserProgress {
    private UUID id;
    private UUID userId;
    private UUID trainerId;
    private int totalScore;
    private int maxPossibleScore;
    private int tasksCompleted;
    private OffsetDateTime lastActivity;
}
