package com.analysts.platform.repository;

import com.analysts.platform.mapper.UserProgressMapper;
import com.analysts.platform.model.UserProgress;
import com.analysts.platform.generated.tables.records.UserProgressRecord;
import org.jooq.DSLContext;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;

import javax.sql.DataSource;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.analysts.platform.generated.Tables.USER_PROGRESS;

public class ProgressRepository {

    private final DSLContext dsl;

    public ProgressRepository(DataSource dataSource) {
        this.dsl = DSL.using(dataSource, SQLDialect.POSTGRES);
    }

    /**
     * Находит запись прогресса пользователя по конкретному тренажёру.
     *
     * @param userId    идентификатор пользователя
     * @param trainerId идентификатор тренажёра
     * @return {@link Optional} с прогрессом, либо пустой, если записи нет
     */
    public Optional<UserProgress> findByUserIdAndTrainerId(UUID userId, UUID trainerId) {
        return dsl.selectFrom(USER_PROGRESS)
                .where(USER_PROGRESS.USER_ID.eq(userId).and(USER_PROGRESS.TRAINER_ID.eq(trainerId)))
                .fetchOptional()
                .map(UserProgressMapper.INSTANCE::toModel);
    }

    /**
     * Возвращает весь прогресс пользователя, отсортированный по дате последней активности.
     *
     * @param userId идентификатор пользователя
     * @return список {@link UserProgress} в порядке убывания {@code lastActivity}
     */
    public List<UserProgress> findByUserId(UUID userId) {
        return dsl.selectFrom(USER_PROGRESS)
                .where(USER_PROGRESS.USER_ID.eq(userId))
                .orderBy(USER_PROGRESS.LAST_ACTIVITY.desc())
                .fetch()
                .map(UserProgressMapper.INSTANCE::toModel);
    }

    /**
     * Создаёт или обновляет прогресс пользователя по тренажёру (upsert по user_id + trainer_id).
     *
     * @param progress прогресс для сохранения; поле {@code id} устанавливается при первом сохранении
     * @return тот же объект прогресса с актуальными {@code id} и {@code lastActivity}
     */
    public UserProgress upsert(UserProgress progress) {
        OffsetDateTime now = OffsetDateTime.now();
        Optional<UserProgress> existing = findByUserIdAndTrainerId(
                progress.getUserId(), progress.getTrainerId());

        if (existing.isEmpty()) {
            UUID id = UUID.randomUUID();
            dsl.insertInto(USER_PROGRESS)
                    .set(USER_PROGRESS.ID, id)
                    .set(USER_PROGRESS.USER_ID, progress.getUserId())
                    .set(USER_PROGRESS.TRAINER_ID, progress.getTrainerId())
                    .set(USER_PROGRESS.TOTAL_SCORE, progress.getTotalScore())
                    .set(USER_PROGRESS.MAX_POSSIBLE_SCORE, progress.getMaxPossibleScore())
                    .set(USER_PROGRESS.TASKS_COMPLETED, progress.getTasksCompleted())
                    .set(USER_PROGRESS.LAST_ACTIVITY, now)
                    .execute();
            progress.setId(id);
        } else {
            dsl.update(USER_PROGRESS)
                    .set(USER_PROGRESS.TOTAL_SCORE, progress.getTotalScore())
                    .set(USER_PROGRESS.MAX_POSSIBLE_SCORE, progress.getMaxPossibleScore())
                    .set(USER_PROGRESS.TASKS_COMPLETED, progress.getTasksCompleted())
                    .set(USER_PROGRESS.LAST_ACTIVITY, now)
                    .where(USER_PROGRESS.USER_ID.eq(progress.getUserId())
                            .and(USER_PROGRESS.TRAINER_ID.eq(progress.getTrainerId())))
                    .execute();
            progress.setId(existing.get().getId());
        }
        progress.setLastActivity(now);
        return progress;
    }
}
