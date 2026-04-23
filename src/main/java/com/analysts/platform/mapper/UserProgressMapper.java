package com.analysts.platform.mapper;

import com.analysts.platform.generated.tables.records.UserProgressRecord;
import com.analysts.platform.model.UserProgress;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface UserProgressMapper {

    UserProgressMapper INSTANCE = Mappers.getMapper(UserProgressMapper.class);

    /**
     * Преобразует JOOQ-запись прогресса в доменную модель.
     *
     * @param record JOOQ-запись из таблицы {@code user_progress}; не должна быть {@code null}
     * @return доменная модель {@link UserProgress}
     */
    UserProgress toModel(UserProgressRecord record);
}
