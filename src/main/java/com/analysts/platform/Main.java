package com.analysts.platform;

import com.analysts.platform.config.AppConfig;
import com.analysts.platform.config.DatabaseConfig;
import com.analysts.platform.config.JacksonConfig;
import com.analysts.platform.controller.AuthController;
import com.analysts.platform.controller.TaskController;
import com.analysts.platform.controller.TrainerController;
import com.analysts.platform.controller.UserController;
import com.analysts.platform.exception.AppException;
import com.analysts.platform.exception.ErrorResponse;
import com.analysts.platform.repository.*;
import com.analysts.platform.security.JwtUtil;
import com.analysts.platform.service.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zaxxer.hikari.HikariDataSource;
import io.javalin.Javalin;
import io.javalin.json.JavalinJackson;
import io.javalin.openapi.plugin.OpenApiPlugin;
import io.javalin.openapi.plugin.swagger.SwaggerPlugin;
import liquibase.Liquibase;
import liquibase.database.DatabaseFactory;
import liquibase.database.jvm.JdbcConnection;
import liquibase.resource.ClassLoaderResourceAccessor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;

public class Main {

    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) throws Exception {
        AppConfig config = AppConfig.load();
        ObjectMapper mapper = JacksonConfig.createMapper();
        HikariDataSource dataSource = DatabaseConfig.createDataSource(config);

        runMigrations(dataSource);

        UserRepository userRepo = new UserRepository(dataSource);
        TrainerRepository trainerRepo = new TrainerRepository(dataSource);
        TaskRepository taskRepo = new TaskRepository(dataSource);
        AttemptRepository attemptRepo = new AttemptRepository(dataSource);
        ProgressRepository progressRepo = new ProgressRepository(dataSource);

        JwtUtil jwtUtil = new JwtUtil(config.jwtSecret());
        ScoringService scoringService = new ScoringService(mapper);
        AuthService authService = new AuthService(userRepo, jwtUtil);
        TrainerService trainerService = new TrainerService(trainerRepo, taskRepo, mapper);
        TaskService taskService = new TaskService(taskRepo, attemptRepo, progressRepo, scoringService, mapper);
        UserService userService = new UserService(userRepo, progressRepo, attemptRepo, trainerRepo, taskRepo);

        Javalin app = Javalin.create(cfg -> {
            cfg.jsonMapper(new JavalinJackson(mapper, false));
            cfg.bundledPlugins.enableCors(cors -> cors.addRule(it -> it.anyHost()));
            cfg.registerPlugin(new OpenApiPlugin(openapi -> openapi
                    .withDocumentationPath("/openapi")
                    .withDefinitionConfiguration((version, definition) -> definition
                            .withOpenApiInfo(info -> {
                                info.setTitle("Train Platform API");
                                info.setVersion("1.0.0");
                                info.setDescription("REST API платформы обучения аналитиков данных");
                            })
                            .withSecurity(security -> security.withBearerAuth("BearerAuth"))
                    )
            ));
            cfg.registerPlugin(new SwaggerPlugin(swagger -> {
                swagger.setDocumentationPath("/openapi");
                swagger.setUiPath("/swagger");
            }));
        });

        app.before("/api/tasks/*", ctx -> requireAuth(ctx, jwtUtil));
        app.before("/api/users/*", ctx -> requireAuth(ctx, jwtUtil));

        new AuthController(authService).registerRoutes(app);
        new TrainerController(trainerService).registerRoutes(app);
        new TaskController(taskService).registerRoutes(app);
        new UserController(userService).registerRoutes(app);

        app.get("/health", ctx -> ctx.json("{\"status\":\"ok\"}"));

        app.exception(AppException.class, (e, ctx) ->
                ctx.status(e.getStatus()).json(new ErrorResponse(e.getMessage())));

        app.exception(IllegalArgumentException.class, (e, ctx) ->
                ctx.status(400).json(new ErrorResponse("Неверный формат запроса: " + e.getMessage())));

        app.exception(Exception.class, (e, ctx) -> {
            log.error("Unhandled exception", e);
            ctx.status(500).json(new ErrorResponse("Внутренняя ошибка сервера"));
        });

        app.start(config.port());
        log.info("Сервер запущен на порту {}", config.port());
    }

    private static void requireAuth(io.javalin.http.Context ctx, JwtUtil jwtUtil) {
        String auth = ctx.header("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) {
            throw AppException.unauthorized("Требуется авторизация");
        }
        try {
            java.util.UUID userId = jwtUtil.validateAndGetUserId(auth.substring(7));
            ctx.attribute("userId", userId);
        } catch (Exception e) {
            throw AppException.unauthorized("Недействительный токен");
        }
    }

    private static void runMigrations(HikariDataSource dataSource) throws Exception {
        try (Connection conn = dataSource.getConnection()) {
            var database = DatabaseFactory.getInstance()
                    .findCorrectDatabaseImplementation(new JdbcConnection(conn));
            try (Liquibase liquibase = new Liquibase(
                    "db/changelog/db.changelog-master.xml",
                    new ClassLoaderResourceAccessor(),
                    database)) {
                liquibase.update("");
                log.info("Миграции БД выполнены успешно");
            }
        }
    }
}
