package com.analysts.platform.model.content;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record OpenContent(
        @JsonProperty("description") String description,
        @JsonProperty("context") String context,
        @JsonProperty("requirements") List<String> requirements
) {}
