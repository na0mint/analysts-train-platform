package com.analysts.platform.controller;

import com.analysts.platform.dto.AttemptResultDto;
import com.analysts.platform.dto.SubmitAnswerRequest;
import com.analysts.platform.dto.TaskDto;
import com.analysts.platform.service.TaskService;
import io.javalin.Javalin;
import io.javalin.http.Context;
import io.javalin.openapi.*;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    /**
     * Регистрирует маршруты для получения заданий и отправки ответов.
     *
     * @param app экземпляр Javalin-приложения
     */
    public void registerRoutes(Javalin app) {
        app.get("/api/tasks/{id}", this::getTaskById);
        app.post("/api/tasks/{id}/submit", this::submitAnswer);
    }

    @OpenApi(
            path = "/api/tasks/{id}",
            methods = HttpMethod.GET,
            summary = "Получить задание по ID",
            tags = {"Задания"},
            security = @OpenApiSecurity(name = "BearerAuth"),
            pathParams = {
                    @OpenApiParam(name = "id", type = UUID.class, description = "Идентификатор задания")
            },
            responses = {
                    @OpenApiResponse(status = "200", content = @OpenApiContent(from = TaskDto.class)),
                    @OpenApiResponse(status = "401", description = "Требуется авторизация"),
                    @OpenApiResponse(status = "404", description = "Задание не найдено")
            }
    )
    private void getTaskById(Context ctx) {
        UUID id = UUID.fromString(ctx.pathParam("id"));
        ctx.json(taskService.getTaskById(id));
    }

    @OpenApi(
            path = "/api/tasks/{id}/submit",
            methods = HttpMethod.POST,
            summary = "Отправить ответ на задание",
            tags = {"Задания"},
            security = @OpenApiSecurity(name = "BearerAuth"),
            pathParams = {
                    @OpenApiParam(name = "id", type = UUID.class, description = "Идентификатор задания")
            },
            requestBody = @OpenApiRequestBody(
                    required = true,
                    content = @OpenApiContent(from = SubmitAnswerRequest.class)
            ),
            responses = {
                    @OpenApiResponse(status = "201", content = @OpenApiContent(from = AttemptResultDto.class)),
                    @OpenApiResponse(status = "401", description = "Требуется авторизация"),
                    @OpenApiResponse(status = "404", description = "Задание не найдено")
            }
    )
    private void submitAnswer(Context ctx) {
        UUID taskId = UUID.fromString(ctx.pathParam("id"));
        UUID userId = ctx.attribute("userId");
        SubmitAnswerRequest req = ctx.bodyAsClass(SubmitAnswerRequest.class);
        ctx.status(201).json(taskService.submitAnswer(taskId, userId, req));
    }
}
