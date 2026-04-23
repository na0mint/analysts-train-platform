package com.analysts.platform.repository;

import com.analysts.platform.mapper.TrainerMapper;
import com.analysts.platform.model.Trainer;
import com.analysts.platform.generated.tables.records.TrainersRecord;
import org.jooq.DSLContext;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;

import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.analysts.platform.generated.Tables.TRAINERS;

public class TrainerRepository {

    private final DSLContext dsl;

    public TrainerRepository(DataSource dataSource) {
        this.dsl = DSL.using(dataSource, SQLDialect.POSTGRES);
    }

    /**
     * Возвращает все тренажёры, отсортированные по дате создания.
     *
     * @return список {@link Trainer} в порядке возрастания {@code createdAt}
     */
    public List<Trainer> findAll() {
        return dsl.selectFrom(TRAINERS)
                .orderBy(TRAINERS.CREATED_AT.asc())
                .fetch()
                .map(TrainerMapper.INSTANCE::toModel);
    }

    /**
     * Находит тренажёр по идентификатору.
     *
     * @param id идентификатор тренажёра
     * @return {@link Optional} с тренажёром, либо пустой, если не найден
     */
    public Optional<Trainer> findById(UUID id) {
        return dsl.selectFrom(TRAINERS)
                .where(TRAINERS.ID.eq(id))
                .fetchOptional()
                .map(TrainerMapper.INSTANCE::toModel);
    }
}
