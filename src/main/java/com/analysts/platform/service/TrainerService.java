package com.analysts.platform.service;

import com.analysts.platform.dto.TaskDto;
import com.analysts.platform.dto.TrainerDetailDto;
import com.analysts.platform.dto.TrainerDto;
import com.analysts.platform.exception.AppException;
import com.analysts.platform.mapper.TrainerMapper;
import com.analysts.platform.model.Task;
import com.analysts.platform.model.Trainer;
import com.analysts.platform.model.content.ErrorFindingContent;
import com.analysts.platform.model.content.OpenContent;
import com.analysts.platform.model.content.TestContent;
import com.analysts.platform.repository.TaskRepository;
import com.analysts.platform.repository.TrainerRepository;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
public class TrainerService {

    private final TrainerRepository trainerRepository;
    private final TaskRepository taskRepository;
    private final ObjectMapper mapper;

    /**
     * Возвращает список всех тренажёров.
     *
     * @return список {@link TrainerDto} для всех тренажёров
     */
    public List<TrainerDto> getAllTrainers() {
        return trainerRepository.findAll().stream().map(TrainerMapper.INSTANCE::toDto).toList();
    }

    /**
     * Возвращает тренажёр вместе с заданиями (без правильных ответов).
     *
     * @param id идентификатор тренажёра
     * @return {@link TrainerDetailDto} с заданиями без правильных ответов
     * @throws AppException если тренажёр не найден
     */
    public TrainerDetailDto getTrainerById(UUID id) {
        Trainer trainer = trainerRepository.findById(id)
                .orElseThrow(() -> AppException.notFound("Тренажёр не найден"));
        List<Task> tasks = taskRepository.findByTrainerId(id);
        List<TaskDto> taskDtos = tasks.stream().map(t -> toPublicTaskDto(t, mapper)).toList();
        return new TrainerDetailDto(
                trainer.getId(), trainer.getTitle(), trainer.getDescription(),
                trainer.getCategory(), trainer.getDifficulty(), trainer.getTaskCount(),
                trainer.getCreatedAt(), taskDtos
        );
    }

    /**
     * Преобразует задание в DTO, скрывая правильные ответы из публичного контента.
     *
     * @param task   задание с полным содержимым
     * @param mapper Jackson ObjectMapper для десериализации JSON-контента
     * @return {@link TaskDto} с замаскированными правильными ответами
     */
    public static TaskDto toPublicTaskDto(Task task, ObjectMapper mapper) {
        Object publicContent = buildPublicContent(task, mapper);
        return new TaskDto(task.getId(), task.getTrainerId(), task.getTitle(),
                task.getDescription(), task.getTaskType().name(), publicContent,
                task.getMaxScore(), task.getPosition());
    }

    private static Object buildPublicContent(Task task, ObjectMapper mapper) {
        try {
            return switch (task.getTaskType()) {
                case TEST -> {
                    TestContent c = mapper.readValue(task.getContentJson(), TestContent.class);
                    yield new PublicTestContent(c.question(), c.multiple(), c.publicOptions());
                }
                case ERROR_FINDING -> {
                    ErrorFindingContent c = mapper.readValue(task.getContentJson(), ErrorFindingContent.class);
                    yield new PublicErrorContent(c.description(), c.content(), c.publicCandidates());
                }
                case OPEN -> mapper.readValue(task.getContentJson(), OpenContent.class);
            };
        } catch (Exception e) {
            return task.getContentJson();
        }
    }

    public record PublicTestContent(
            @JsonProperty("question") String question,
            @JsonProperty("multiple") boolean multiple,
            @JsonProperty("options") List<TestContent.PublicOption> options) {}

    public record PublicErrorContent(
            @JsonProperty("description") String description,
            @JsonProperty("content") String content,
            @JsonProperty("candidates") List<ErrorFindingContent.PublicCandidate> candidates) {}
}
