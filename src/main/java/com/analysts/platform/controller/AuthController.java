package com.analysts.platform.controller;

import com.analysts.platform.dto.AuthResponse;
import com.analysts.platform.dto.LoginRequest;
import com.analysts.platform.dto.RegisterRequest;
import com.analysts.platform.service.AuthService;
import com.analysts.platform.util.ValidationUtil;
import io.javalin.Javalin;
import io.javalin.http.Context;
import io.javalin.openapi.*;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * Регистрирует маршруты аутентификации: регистрация и вход.
     *
     * @param app экземпляр Javalin-приложения
     */
    public void registerRoutes(Javalin app) {
        app.post("/api/auth/register", this::register);
        app.post("/api/auth/login", this::login);
    }

    @OpenApi(
            path = "/api/auth/register",
            methods = HttpMethod.POST,
            summary = "Регистрация нового пользователя",
            tags = {"Аутентификация"},
            requestBody = @OpenApiRequestBody(
                    required = true,
                    content = @OpenApiContent(from = RegisterRequest.class)
            ),
            responses = {
                    @OpenApiResponse(status = "201", content = @OpenApiContent(from = AuthResponse.class)),
                    @OpenApiResponse(status = "409", description = "Пользователь с таким email или username уже существует")
            }
    )
    private void register(Context ctx) {
        RegisterRequest req = ctx.bodyAsClass(RegisterRequest.class);
        ValidationUtil.validate(req);
        ctx.status(201).json(authService.register(req));
    }

    @OpenApi(
            path = "/api/auth/login",
            methods = HttpMethod.POST,
            summary = "Вход в систему",
            tags = {"Аутентификация"},
            requestBody = @OpenApiRequestBody(
                    required = true,
                    content = @OpenApiContent(from = LoginRequest.class)
            ),
            responses = {
                    @OpenApiResponse(status = "200", content = @OpenApiContent(from = AuthResponse.class)),
                    @OpenApiResponse(status = "401", description = "Неверный email или пароль")
            }
    )
    private void login(Context ctx) {
        LoginRequest req = ctx.bodyAsClass(LoginRequest.class);
        ValidationUtil.validate(req);
        ctx.json(authService.login(req));
    }
}
