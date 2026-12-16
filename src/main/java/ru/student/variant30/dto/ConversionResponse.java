package ru.student.variant30.dto;

/** Результат перевода числа между системами счисления. */
public record ConversionResponse(
        String input,
        int sourceBase,
        int targetBase,
        String result
) {
}
