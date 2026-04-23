package com.analysts.platform.service;

import com.analysts.platform.dto.SubmitAnswerRequest;
import com.analysts.platform.model.Task;
import com.analysts.platform.model.content.ErrorFindingContent;
import com.analysts.platform.model.content.OpenContent;
import com.analysts.platform.model.content.TestContent;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@RequiredArgsConstructor
public class ScoringService {

    private final ObjectMapper mapper;

    /**
     * Результат проверки ответа: набранные баллы, флаг правильности и текстовый фидбэк.
     *
     * @param score    набранные баллы
     * @param correct  {@code true}, если ответ полностью правильный
     * @param feedback текстовый комментарий к ответу
     */
    public record ScoringResult(int score, boolean correct, String feedback) {}

    /**
     * Оценивает ответ пользователя в зависимости от типа задания.
     *
     * @param task   задание с типом и содержимым
     * @param answer ответ пользователя
     * @return {@link ScoringResult} с баллами и фидбэком
     */
    public ScoringResult score(Task task, SubmitAnswerRequest answer) {
        return switch (task.getTaskType()) {
            case TEST -> scoreTest(task, answer);
            case ERROR_FINDING -> scoreErrorFinding(task, answer);
            case OPEN -> scoreOpen(task, answer);
        };
    }

    private ScoringResult scoreTest(Task task, SubmitAnswerRequest answer) {
        try {
            TestContent content = mapper.readValue(task.getContentJson(), TestContent.class);
            List<Integer> selected = answer.selectedOptionIds();
            if (selected == null || selected.isEmpty()) {
                return new ScoringResult(0, false, "Ответ не выбран.");
            }

            List<Integer> correct = content.correctIds();
            if (content.multiple()) {
                Set<Integer> selectedSet = new HashSet<>(selected);
                Set<Integer> correctSet = new HashSet<>(correct);
                long matches = selectedSet.stream().filter(correctSet::contains).count();
                int s = (int) Math.round((double) matches / correctSet.size() * task.getMaxScore());
                boolean isCorrect = selectedSet.equals(correctSet);
                String fb = isCorrect
                        ? "Все ответы верны!"
                        : String.format("Правильных: %d из %d.", matches, correctSet.size());
                return new ScoringResult(s, isCorrect, fb);
            } else {
                boolean isCorrect = selected.size() == 1 && correct.contains(selected.get(0));
                int s = isCorrect ? task.getMaxScore() : 0;
                String fb = isCorrect ? "Верно!" : "Неверно. Попробуйте ещё раз.";
                return new ScoringResult(s, isCorrect, fb);
            }
        } catch (Exception e) {
            return new ScoringResult(0, false, "Ошибка обработки ответа.");
        }
    }

    private ScoringResult scoreErrorFinding(Task task, SubmitAnswerRequest answer) {
        try {
            ErrorFindingContent content = mapper.readValue(task.getContentJson(), ErrorFindingContent.class);
            List<Integer> identified = answer.identifiedErrorIds();
            if (identified == null || identified.isEmpty()) {
                return new ScoringResult(0, false, "Ни одна ошибка не выбрана.");
            }

            List<Integer> actualErrors = content.errorIds();
            Set<Integer> identifiedSet = new HashSet<>(identified);
            Set<Integer> errorSet = new HashSet<>(actualErrors);
            long correct = identifiedSet.stream().filter(errorSet::contains).count();
            int s = (int) Math.round((double) correct / errorSet.size() * task.getMaxScore());
            boolean isCorrect = identifiedSet.equals(errorSet);
            String fb = String.format("Найдено верно: %d из %d ошибок.", correct, errorSet.size());
            return new ScoringResult(s, isCorrect, fb);
        } catch (Exception e) {
            return new ScoringResult(0, false, "Ошибка обработки ответа.");
        }
    }

    private ScoringResult scoreOpen(Task task, SubmitAnswerRequest answer) {
        String text = answer.answerText();
        if (text == null || text.isBlank()) {
            return new ScoringResult(0, false, "Ответ не может быть пустым.");
        }
        int wordCount = text.trim().split("\\s+").length;
        if (wordCount < 10) {
            int partial = task.getMaxScore() / 2;
            return new ScoringResult(partial, false,
                    "Ответ засчитан частично. Рекомендуем развернуть ответ подробнее.");
        }
        return new ScoringResult(task.getMaxScore(), true,
                "Ответ принят! Самостоятельная проработка засчитана.");
    }
}
