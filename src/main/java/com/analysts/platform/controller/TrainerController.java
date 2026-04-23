package com.analysts.platform.controller;

import com.analysts.platform.dto.TrainerDetailDto;
import com.analysts.platform.dto.TrainerDto;
import com.analysts.platform.service.TrainerService;
import io.javalin.Javalin;
import io.javalin.http.Context;
import io.javalin.openapi.*;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@RequiredArgsConstructor
public class TrainerController {

    private final TrainerService trainerService;

    /**
     * Регистрирует маршруты для работы с тренажёрами.
     *
     * @param app экземпляр Javalin-приложения
     */
    public void registerRoutes(Javalin app) {
        app.get("/api/trainers", this::getAllTrainers);
        app.get("/api/trainers/{id}", this::getTrainerById);
    }

    @OpenApi(
            path = "/api/trainers",
            methods = HttpMethod.GET,
            summary = "Список всех тренажёров",
            tags = {"Тренажёры"},
            responses = {
                    @OpenApiResponse(status = "200", content = @OpenApiContent(from = TrainerDto[].class))
            }
    )
    private void getAllTrainers(Context ctx) {
        ctx.json(trainerService.getAllTrainers());
    }

    @OpenApi(
            path = "/api/trainers/{id}",
            methods = HttpMethod.GET,
            summary = "Тренажёр с заданиями",
            tags = {"Тренажёры"},
            pathParams = {
                    @OpenApiParam(name = "id", type = UUID.class, description = "Идентификатор тренажёра")
            },
            responses = {
                    @OpenApiResponse(status = "200", content = @OpenApiContent(from = TrainerDetailDto.class)),
                    @OpenApiResponse(status = "404", description = "Тренажёр не найден")
            }
    )
    private void getTrainerById(Context ctx) {
        UUID id = UUID.fromString(ctx.pathParam("id"));
        ctx.json(trainerService.getTrainerById(id));
    }
}
