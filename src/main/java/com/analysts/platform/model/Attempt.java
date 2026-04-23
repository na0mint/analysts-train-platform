package com.analysts.platform.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Attempt {
    private UUID id;
    private UUID userId;
    private UUID taskId;
    private String answerJson;
    private int score;
    private int maxScore;
    private boolean correct;
    private String feedback;
    private OffsetDateTime submittedAt;
}
