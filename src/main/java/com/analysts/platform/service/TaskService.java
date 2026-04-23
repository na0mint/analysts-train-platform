package com.analysts.platform.service;

import com.analysts.platform.dto.AttemptResultDto;
import com.analysts.platform.dto.SubmitAnswerRequest;
import com.analysts.platform.dto.TaskDto;
import com.analysts.platform.exception.AppException;
import com.analysts.platform.model.Attempt;
import com.analysts.platform.model.Task;
import com.analysts.platform.model.UserProgress;
import com.analysts.platform.repository.AttemptRepository;
import com.analysts.platform.repository.ProgressRepository;
import com.analysts.platform.repository.TaskRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final AttemptRepository attemptRepository;
    private final ProgressRepository progressRepository;
    private final ScoringService scoringService;
    private final ObjectMapper mapper;

    /**
     * Возвращает задание по идентификатору без правильных ответов.
     *
     * @param id идентификатор задания
     * @return {@link TaskDto} с замаскированными правильными ответами
     * @throws AppException если задание не найдено
     */
    public TaskDto getTaskById(UUID id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> AppException.notFound("Задание не найдено"));
        return TrainerService.toPublicTaskDto(task, mapper);
    }

    /**
     * Принимает ответ пользователя, оценивает его и сохраняет попытку, обновляя прогресс.
     *
     * @param taskId  идентификатор задания
     * @param userId  идентификатор пользователя
     * @param request ответ пользователя
     * @return {@link AttemptResultDto} с результатом оценки и баллами
     * @throws AppException если задание не найдено
     */
    public AttemptResultDto submitAnswer(UUID taskId, UUID userId, SubmitAnswerRequest request) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> AppException.notFound("Задание не найдено"));

        ScoringService.ScoringResult result = scoringService.score(task, request);

        String answerJson;
        try {
            answerJson = mapper.writeValueAsString(request);
        } catch (JsonProcessingException e) {
            answerJson = "{}";
        }

        Attempt attempt = new Attempt();
        attempt.setUserId(userId);
        attempt.setTaskId(taskId);
        attempt.setAnswerJson(answerJson);
        attempt.setScore(result.score());
        attempt.setMaxScore(task.getMaxScore());
        attempt.setCorrect(result.correct());
        attempt.setFeedback(result.feedback());
        attemptRepository.save(attempt);

        updateProgress(userId, task);

        int percentage = task.getMaxScore() > 0
                ? (int) Math.round((double) result.score() / task.getMaxScore() * 100)
                : 0;

        return new AttemptResultDto(
                attempt.getId(), taskId,
                result.score(), task.getMaxScore(),
                result.correct(), result.feedback(),
                percentage, attempt.getSubmittedAt()
        );
    }

    private void updateProgress(UUID userId, Task task) {
        UUID trainerId = task.getTrainerId();
        List<Task> allTasks = taskRepository.findByTrainerId(trainerId);
        int maxPossible = allTasks.stream().mapToInt(Task::getMaxScore).sum();

        int totalScore = 0;
        int tasksCompleted = 0;
        for (Task t : allTasks) {
            if (attemptRepository.hasAttempt(userId, t.getId())) {
                tasksCompleted++;
                totalScore += attemptRepository.findBestScoreByUserIdAndTaskId(userId, t.getId()).orElse(0);
            }
        }

        UserProgress progress = new UserProgress();
        progress.setUserId(userId);
        progress.setTrainerId(trainerId);
        progress.setTotalScore(totalScore);
        progress.setMaxPossibleScore(maxPossible);
        progress.setTasksCompleted(tasksCompleted);
        progressRepository.upsert(progress);
    }
}
