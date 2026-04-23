package com.analysts.platform.service;

import com.analysts.platform.dto.ProgressDto;
import com.analysts.platform.dto.UserAttemptDto;
import com.analysts.platform.dto.UserProfileDto;
import com.analysts.platform.exception.AppException;
import com.analysts.platform.model.User;
import com.analysts.platform.model.UserProgress;
import com.analysts.platform.repository.AttemptRepository;
import com.analysts.platform.repository.ProgressRepository;
import com.analysts.platform.repository.TaskRepository;
import com.analysts.platform.repository.TrainerRepository;
import com.analysts.platform.repository.UserRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final ProgressRepository progressRepository;
    private final AttemptRepository attemptRepository;
    private final TrainerRepository trainerRepository;
    private final TaskRepository taskRepository;

    /**
     * Возвращает профиль пользователя с агрегированной статистикой.
     *
     * @param userId идентификатор пользователя
     * @return {@link UserProfileDto} с профилем и суммарной статистикой
     * @throws AppException если пользователь не найден
     */
    public UserProfileDto getProfile(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> AppException.notFound("Пользователь не найден"));

        List<UserProgress> allProgress = progressRepository.findByUserId(userId);
        int totalScore = allProgress.stream().mapToInt(UserProgress::getTotalScore).sum();
        int tasksCompleted = allProgress.stream().mapToInt(UserProgress::getTasksCompleted).sum();

        return new UserProfileDto(
                user.getId(), user.getUsername(), user.getEmail(),
                totalScore, allProgress.size(), tasksCompleted, user.getCreatedAt()
        );
    }

    /**
     * Возвращает прогресс пользователя по каждому тренажёру, включая тренажёры без попыток.
     *
     * @param userId идентификатор пользователя
     * @return список {@link ProgressDto} по каждому тренажёру
     */
    public List<ProgressDto> getProgress(UUID userId) {
        List<UserProgress> progressList = progressRepository.findByUserId(userId);
        return trainerRepository.findAll().stream().map(trainer -> {
            int totalTasks = taskRepository.countByTrainerId(trainer.getId());
            int maxPossible = taskRepository.sumMaxScoreByTrainerId(trainer.getId());
            return progressList.stream()
                    .filter(p -> p.getTrainerId().equals(trainer.getId()))
                    .findFirst()
                    .map(p -> new ProgressDto(
                            trainer.getId(), trainer.getTitle(),
                            p.getTotalScore(), maxPossible,
                            p.getTasksCompleted(), totalTasks,
                            maxPossible > 0 ? (int) Math.round((double) p.getTotalScore() / maxPossible * 100) : 0,
                            p.getLastActivity()
                    ))
                    .orElse(new ProgressDto(trainer.getId(), trainer.getTitle(),
                            0, maxPossible, 0, totalTasks, 0, null));
        }).toList();
    }

    /**
     * Возвращает историю всех попыток пользователя с названиями заданий и тренажёров.
     *
     * @param userId идентификатор пользователя
     * @return список {@link UserAttemptDto} в порядке убывания даты
     */
    public List<UserAttemptDto> getAttempts(UUID userId) {
        return attemptRepository.findByUserId(userId).stream()
                .flatMap(a -> taskRepository.findById(a.getTaskId()).stream().map(task -> {
                    var trainer = trainerRepository.findById(task.getTrainerId()).orElse(null);
                    int pct = a.getMaxScore() > 0
                            ? (int) Math.round((double) a.getScore() / a.getMaxScore() * 100)
                            : 0;
                    return new UserAttemptDto(
                            a.getId(), a.getTaskId(),
                            task.getTitle(), task.getTaskType().name(),
                            task.getTrainerId(), trainer != null ? trainer.getTitle() : "—",
                            a.getScore(), a.getMaxScore(), pct, a.getSubmittedAt()
                    );
                }))
                .toList();
    }
}
