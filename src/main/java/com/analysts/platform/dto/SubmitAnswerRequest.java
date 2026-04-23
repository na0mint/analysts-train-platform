package com.analysts.platform.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record SubmitAnswerRequest(
        @JsonProperty("selectedOptionIds") List<Integer> selectedOptionIds,
        @JsonProperty("identifiedErrorIds") List<Integer> identifiedErrorIds,
        @JsonProperty("answerText") String answerText
) {}
