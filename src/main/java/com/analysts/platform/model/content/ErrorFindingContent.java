package com.analysts.platform.model.content;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record ErrorFindingContent(
        @JsonProperty("description") String description,
        @JsonProperty("content") String content,
        @JsonProperty("candidates") List<Candidate> candidates
) {
    public record Candidate(
            @JsonProperty("id") int id,
            @JsonProperty("description") String description,
            @JsonProperty("isError") boolean isError
    ) {}

    public record PublicCandidate(
            @JsonProperty("id") int id,
            @JsonProperty("description") String description
    ) {}

    /**
     * Возвращает кандидатов без флага ошибки.
     *
     * @return список публичных кандидатов без поля {@code isError}
     */
    public List<PublicCandidate> publicCandidates() {
        return candidates.stream().map(c -> new PublicCandidate(c.id(), c.description())).toList();
    }

    /**
     * Возвращает идентификаторы кандидатов, являющихся ошибками.
     *
     * @return список идентификаторов кандидатов, у которых {@code isError == true}
     */
    public List<Integer> errorIds() {
        return candidates.stream().filter(Candidate::isError).map(Candidate::id).toList();
    }
}
