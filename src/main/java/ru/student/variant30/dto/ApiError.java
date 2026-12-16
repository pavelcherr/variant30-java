package ru.student.variant30.dto;

/** Единый формат ответа сервера при ошибке пользовательского ввода. */
public record ApiError(
        String error,
        String details
) {
}
