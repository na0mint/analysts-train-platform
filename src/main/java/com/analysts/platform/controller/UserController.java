package com.analysts.platform.controller;

import com.analysts.platform.dto.ProgressDto;
import com.analysts.platform.dto.UserAttemptDto;
import com.analysts.platform.dto.UserProfileDto;
import com.analysts.platform.service.UserService;
import io.javalin.Javalin;
import io.javalin.http.Context;
import io.javalin.openapi.*;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * Регистрирует маршруты личного кабинета: профиль, прогресс и история попыток.
     *
     * @param app экземпляр Javalin-приложения
     */
    public void registerRoutes(Javalin app) {
        app.get("/api/users/me", this::getProfile);
        app.get("/api/users/me/progress", this::getProgress);
        app.get("/api/users/me/attempts", this::getAttempts);
    }

    @OpenApi(
            path = "/api/users/me",
            methods = HttpMethod.GET,
            summary = "Профиль текущего пользователя",
            tags = {"Пользователь"},
            security = @OpenApiSecurity(name = "BearerAuth"),
            responses = {
                    @OpenApiResponse(status = "200", content = @OpenApiContent(from = UserProfileDto.class)),
                    @OpenApiResponse(status = "401", description = "Требуется авторизация")
            }
    )
    private void getProfile(Context ctx) {
        UUID userId = ctx.attribute("userId");
        ctx.json(userService.getProfile(userId));
    }

    @OpenApi(
            path = "/api/users/me/progress",
            methods = HttpMethod.GET,
            summary = "Прогресс по тренажёрам",
            tags = {"Пользователь"},
            security = @OpenApiSecurity(name = "BearerAuth"),
            responses = {
                    @OpenApiResponse(status = "200", content = @OpenApiContent(from = ProgressDto[].class)),
                    @OpenApiResponse(status = "401", description = "Требуется авторизация")
            }
    )
    private void getProgress(Context ctx) {
        UUID userId = ctx.attribute("userId");
        ctx.json(userService.getProgress(userId));
    }

    @OpenApi(
            path = "/api/users/me/attempts",
            methods = HttpMethod.GET,
            summary = "История попыток пользователя",
            tags = {"Пользователь"},
            security = @OpenApiSecurity(name = "BearerAuth"),
            responses = {
                    @OpenApiResponse(status = "200", content = @OpenApiContent(from = UserAttemptDto[].class)),
                    @OpenApiResponse(status = "401", description = "Требуется авторизация")
            }
    )
    private void getAttempts(Context ctx) {
        UUID userId = ctx.attribute("userId");
        ctx.json(userService.getAttempts(userId));
    }
}
