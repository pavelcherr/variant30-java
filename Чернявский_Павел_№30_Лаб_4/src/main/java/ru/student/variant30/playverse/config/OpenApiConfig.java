package ru.student.variant30.playverse.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI playVerseOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("PlayVerse API")
                        .version("1.0.0")
                        .description("Игровой сервер с аккаунтами игроков (вариант 30, Лабораторная работа №4). "
                                + "Развёрнутый сервер: Railway.com."))
                .servers(List.of(
                        new Server().url("https://variant30-java-production.up.railway.app"),
                        new Server().url("http://localhost:8080")));
    }
}