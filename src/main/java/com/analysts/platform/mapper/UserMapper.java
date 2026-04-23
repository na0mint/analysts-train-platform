package com.analysts.platform.mapper;

import com.analysts.platform.generated.tables.records.UsersRecord;
import com.analysts.platform.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface UserMapper {

    UserMapper INSTANCE = Mappers.getMapper(UserMapper.class);

    /**
     * Преобразует JOOQ-запись пользователя в доменную модель.
     *
     * @param record JOOQ-запись из таблицы {@code users}; не должна быть {@code null}
     * @return доменная модель {@link User}
     */
    User toModel(UsersRecord record);
}
