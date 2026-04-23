package com.analysts.platform.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

public class DatabaseConfig {

    /**
     * Создаёт настроенный пул соединений HikariCP на основе параметров приложения.
     *
     * @param cfg конфигурация приложения с параметрами подключения к БД
     * @return готовый к использованию {@link HikariDataSource}
     */
    public static HikariDataSource createDataSource(AppConfig cfg) {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(cfg.dbUrl());
        config.setUsername(cfg.dbUsername());
        config.setPassword(cfg.dbPassword());
        config.setMaximumPoolSize(10);
        config.setMinimumIdle(2);
        config.setConnectionTimeout(30_000);
        config.setIdleTimeout(600_000);
        config.setMaxLifetime(1_800_000);
        config.setAutoCommit(true);
        return new HikariDataSource(config);
    }
}
