package com.analysts.platform.mapper;

import com.analysts.platform.generated.tables.records.TasksRecord;
import com.analysts.platform.model.Task;
import com.analysts.platform.model.TaskType;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper
public interface TaskMapper {

    TaskMapper INSTANCE = Mappers.getMapper(TaskMapper.class);

    /**
     * Преобразует JOOQ-запись задания в доменную модель.
     *
     * @param record JOOQ-запись из таблицы {@code tasks}; не должна быть {@code null}
     * @return доменная модель {@link Task} с десериализованным типом и строковым JSON-контентом
     */
    @Mapping(target = "taskType",
             expression = "java(com.analysts.platform.model.TaskType.valueOf(record.getTaskType()))")
    @Mapping(target = "contentJson",
             expression = "java(record.getContent() != null ? record.getContent().data() : \"{}\")")
    Task toModel(TasksRecord record);
}
