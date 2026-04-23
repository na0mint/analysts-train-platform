package com.analysts.platform.mapper;

import com.analysts.platform.generated.tables.records.AttemptsRecord;
import com.analysts.platform.model.Attempt;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper
public interface AttemptMapper {

    AttemptMapper INSTANCE = Mappers.getMapper(AttemptMapper.class);

    /**
     * Преобразует JOOQ-запись попытки в доменную модель.
     *
     * @param record JOOQ-запись из таблицы {@code attempts}; не должна быть {@code null}
     * @return доменная модель {@link Attempt} со строковым JSON-ответом
     */
    @Mapping(target = "answerJson",
             expression = "java(record.getAnswer() != null ? record.getAnswer().data() : \"{}\")")
    @Mapping(target = "correct", source = "isCorrect")
    Attempt toModel(AttemptsRecord record);
}
