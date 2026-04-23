package com.analysts.platform.repository;

import com.analysts.platform.mapper.TaskMapper;
import com.analysts.platform.model.Task;
import com.analysts.platform.generated.tables.records.TasksRecord;
import org.jooq.DSLContext;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.analysts.platform.generated.Tables.TASKS;

public class TaskRepository {

    private final DSLContext dsl;

    public TaskRepository(DataSource dataSource) {
        this.dsl = DSL.using(dataSource, SQLDialect.POSTGRES);
    }

    /**
     * Находит задание по идентификатору.
     *
     * @param id идентификатор задания
     * @return {@link Optional} с заданием, либо пустой, если не найдено
     */
    public Optional<Task> findById(UUID id) {
        return dsl.selectFrom(TASKS)
                .where(TASKS.ID.eq(id))
                .fetchOptional()
                .map(TaskMapper.INSTANCE::toModel);
    }

    /**
     * Возвращает все задания тренажёра, отсортированные по позиции.
     *
     * @param trainerId идентификатор тренажёра
     * @return список {@link Task} в порядке возрастания {@code position}
     */
    public List<Task> findByTrainerId(UUID trainerId) {
        return dsl.selectFrom(TASKS)
                .where(TASKS.TRAINER_ID.eq(trainerId))
                .orderBy(TASKS.POSITION.asc())
                .fetch()
                .map(TaskMapper.INSTANCE::toModel);
    }

    /**
     * Возвращает количество заданий в тренажёре.
     *
     * @param trainerId идентификатор тренажёра
     * @return количество заданий с данным {@code trainerId}
     */
    public int countByTrainerId(UUID trainerId) {
        return dsl.fetchCount(TASKS, TASKS.TRAINER_ID.eq(trainerId));
    }

    /**
     * Возвращает сумму максимальных баллов по всем заданиям тренажёра.
     *
     * @param trainerId идентификатор тренажёра
     * @return сумма {@code maxScore} всех заданий, либо {@code 0}, если заданий нет
     */
    public int sumMaxScoreByTrainerId(UUID trainerId) {
        BigDecimal sum = dsl.select(DSL.sum(TASKS.MAX_SCORE))
                .from(TASKS)
                .where(TASKS.TRAINER_ID.eq(trainerId))
                .fetchOne(0, BigDecimal.class);
        return sum != null ? sum.intValue() : 0;
    }
}
