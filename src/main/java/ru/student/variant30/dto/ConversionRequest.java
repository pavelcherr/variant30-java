package ru.student.variant30.dto;

/** Данные, которые клиент отправляет серверу для перевода числа. */
public record ConversionRequest(
        String number,
        Integer sourceBase,
        Integer targetBase
) {
}
