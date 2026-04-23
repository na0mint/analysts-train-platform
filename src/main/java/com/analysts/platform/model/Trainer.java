package com.analysts.platform.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Trainer {
    private UUID id;
    private String title;
    private String description;
    private String category;
    private String difficulty;
    private int taskCount;
    private OffsetDateTime createdAt;
}
