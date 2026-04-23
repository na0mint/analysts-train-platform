package com.analysts.platform.repository;

import com.analysts.platform.mapper.AttemptMapper;
import com.analysts.platform.model.Attempt;
import com.analysts.platform.generated.tables.records.AttemptsRecord;
import org.jooq.DSLContext;
import org.jooq.JSON;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;

import javax.sql.DataSource;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.analysts.platform.generated.Tables.ATTEMPTS;

public class AttemptRepository {

    private final DSLContext dsl;

    public AttemptRepository(DataSource dataSource) {
        this.dsl = DSL.using(dataSource, SQLDialect.POSTGRES);
    }

    /**
     * Сохраняет новую попытку и устанавливает сгенерированный идентификатор и время отправки.
     *
     * @param attempt попытка для сохранения; поля {@code id} и {@code submittedAt}
     *                устанавливаются автоматически
     * @return тот же объект попытки с заполненными полями после сохранения
     */
    public Attempt save(Attempt attempt) {
        UUID id = UUID.randomUUID();
        OffsetDateTime now = OffsetDateTime.now();
        dsl.insertInto(ATTEMPTS)
                .set(ATTEMPTS.ID, id)
                .set(ATTEMPTS.USER_ID, attempt.getUserId())
                .set(ATTEMPTS.TASK_ID, attempt.getTaskId())
                .set(ATTEMPTS.ANSWER, JSON.json(attempt.getAnswerJson()))
                .set(ATTEMPTS.SCORE, attempt.getScore())
                .set(ATTEMPTS.MAX_SCORE, attempt.getMaxScore())
                .set(ATTEMPTS.IS_CORRECT, attempt.isCorrect())
                .set(ATTEMPTS.FEEDBACK, attempt.getFeedback())
                .set(ATTEMPTS.SUBMITTED_AT, now)
                .execute();
        attempt.setId(id);
        attempt.setSubmittedAt(now);
        return attempt;
    }

    /**
     * Возвращает все попытки пользователя, отсортированные по дате убывания.
     *
     * @param userId идентификатор пользователя
     * @return список {@link Attempt} в порядке убывания {@code submittedAt}
     */
    public List<Attempt> findByUserId(UUID userId) {
        return dsl.selectFrom(ATTEMPTS)
                .where(ATTEMPTS.USER_ID.eq(userId))
                .orderBy(ATTEMPTS.SUBMITTED_AT.desc())
                .fetch()
                .map(AttemptMapper.INSTANCE::toModel);
    }

    /**
     * Возвращает лучший балл пользователя по конкретному заданию.
     *
     * @param userId идентификатор пользователя
     * @param taskId идентификатор задания
     * @return {@link Optional} с максимальным баллом, либо пустой, если попыток не было
     */
    public Optional<Integer> findBestScoreByUserIdAndTaskId(UUID userId, UUID taskId) {
        Integer max = dsl.select(DSL.max(ATTEMPTS.SCORE))
                .from(ATTEMPTS)
                .where(ATTEMPTS.USER_ID.eq(userId).and(ATTEMPTS.TASK_ID.eq(taskId)))
                .fetchOne(0, Integer.class);
        return Optional.ofNullable(max);
    }

    /**
     * Проверяет, есть ли хотя бы одна попытка пользователя по данному заданию.
     *
     * @param userId идентификатор пользователя
     * @param taskId идентификатор задания
     * @return {@code true}, если существует хотя бы одна попытка
     */
    public boolean hasAttempt(UUID userId, UUID taskId) {
        return dsl.fetchCount(ATTEMPTS,
                ATTEMPTS.USER_ID.eq(userId).and(ATTEMPTS.TASK_ID.eq(taskId))) > 0;
    }
}
