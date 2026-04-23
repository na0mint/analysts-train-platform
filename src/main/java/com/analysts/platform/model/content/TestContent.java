package com.analysts.platform.model.content;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record TestContent(
        @JsonProperty("question") String question,
        @JsonProperty("multiple") boolean multiple,
        @JsonProperty("options") List<Option> options
) {
    public record Option(
            @JsonProperty("id") int id,
            @JsonProperty("text") String text,
            @JsonProperty("isCorrect") boolean isCorrect
    ) {}

    public record PublicOption(
            @JsonProperty("id") int id,
            @JsonProperty("text") String text
    ) {}

    /**
     * Возвращает варианты ответов без флага правильности.
     *
     * @return список публичных вариантов без поля {@code isCorrect}
     */
    public List<PublicOption> publicOptions() {
        return options.stream().map(o -> new PublicOption(o.id(), o.text())).toList();
    }

    /**
     * Возвращает идентификаторы правильных вариантов ответов.
     *
     * @return список идентификаторов вариантов, у которых {@code isCorrect == true}
     */
    public List<Integer> correctIds() {
        return options.stream().filter(Option::isCorrect).map(Option::id).toList();
    }
}
