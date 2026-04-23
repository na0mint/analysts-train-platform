package com.analysts.platform.mapper;

import com.analysts.platform.dto.TrainerDto;
import com.analysts.platform.generated.tables.records.TrainersRecord;
import com.analysts.platform.model.Trainer;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface TrainerMapper {

    TrainerMapper INSTANCE = Mappers.getMapper(TrainerMapper.class);

    /**
     * Преобразует JOOQ-запись тренажёра в доменную модель.
     *
     * @param record JOOQ-запись из таблицы {@code trainers}; не должна быть {@code null}
     * @return доменная модель {@link Trainer}
     */
    Trainer toModel(TrainersRecord record);

    /**
     * Преобразует доменную модель тренажёра в DTO для клиента.
     *
     * @param trainer доменная модель {@link Trainer}; не должна быть {@code null}
     * @return {@link TrainerDto} без списка заданий
     */
    TrainerDto toDto(Trainer trainer);
}
