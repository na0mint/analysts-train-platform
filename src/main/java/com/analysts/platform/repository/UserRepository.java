package com.analysts.platform.repository;

import com.analysts.platform.mapper.UserMapper;
import com.analysts.platform.model.User;
import com.analysts.platform.generated.tables.records.UsersRecord;
import org.jooq.DSLContext;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;

import javax.sql.DataSource;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

import static com.analysts.platform.generated.Tables.USERS;

public class UserRepository {

    private final DSLContext dsl;

    public UserRepository(DataSource dataSource) {
        this.dsl = DSL.using(dataSource, SQLDialect.POSTGRES);
    }

    /**
     * Находит пользователя по идентификатору.
     *
     * @param id идентификатор пользователя
     * @return {@link Optional} с пользователем, либо пустой, если не найден
     */
    public Optional<User> findById(UUID id) {
        return dsl.selectFrom(USERS)
                .where(USERS.ID.eq(id))
                .fetchOptional()
                .map(UserMapper.INSTANCE::toModel);
    }

    /**
     * Находит пользователя по адресу электронной почты.
     *
     * @param email адрес электронной почты для поиска
     * @return {@link Optional} с пользователем, либо пустой, если не найден
     */
    public Optional<User> findByEmail(String email) {
        return dsl.selectFrom(USERS)
                .where(USERS.EMAIL.eq(email))
                .fetchOptional()
                .map(UserMapper.INSTANCE::toModel);
    }

    /**
     * Находит пользователя по имени пользователя.
     *
     * @param username имя пользователя для поиска
     * @return {@link Optional} с пользователем, либо пустой, если не найден
     */
    public Optional<User> findByUsername(String username) {
        return dsl.selectFrom(USERS)
                .where(USERS.USERNAME.eq(username))
                .fetchOptional()
                .map(UserMapper.INSTANCE::toModel);
    }

    /**
     * Сохраняет нового пользователя и устанавливает сгенерированный идентификатор и временные метки.
     *
     * @param user пользователь для сохранения; поля {@code id}, {@code createdAt} и {@code updatedAt}
     *             устанавливаются автоматически
     * @return тот же объект пользователя с заполненными полями после сохранения
     */
    public User save(User user) {
        UUID id = UUID.randomUUID();
        OffsetDateTime now = OffsetDateTime.now();
        dsl.insertInto(USERS)
                .set(USERS.ID, id)
                .set(USERS.USERNAME, user.getUsername())
                .set(USERS.EMAIL, user.getEmail())
                .set(USERS.PASSWORD_HASH, user.getPasswordHash())
                .set(USERS.CREATED_AT, now)
                .set(USERS.UPDATED_AT, now)
                .execute();
        user.setId(id);
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        return user;
    }
}
