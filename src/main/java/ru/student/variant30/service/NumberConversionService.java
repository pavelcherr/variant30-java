package ru.student.variant30.service;

import org.springframework.stereotype.Service;
import ru.student.variant30.dto.ConversionRequest;
import ru.student.variant30.dto.ConversionResponse;

import java.math.BigInteger;
import java.util.Locale;

@Service
public class NumberConversionService {
    private static final int MIN_BASE = 2;
    private static final int MAX_BASE = 16;
    private static final int MAX_NUMBER_LENGTH = 4096;

    /**
     * Проверяет входные данные и переводит беззнаковое целое число
     * из системы sourceBase в систему targetBase.
     */
    public ConversionResponse convert(ConversionRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Тело запроса отсутствует.");
        }

        String number = validateAndNormalizeNumber(request.number());
        int sourceBase = validateBase(request.sourceBase(), "P");
        int targetBase = validateBase(request.targetBase(), "Q");
        validateDigits(number, sourceBase);

        // BigInteger позволяет обрабатывать числа, длина которых больше диапазона long.
        BigInteger decimalValue = new BigInteger(number, sourceBase);
        String converted = decimalValue.toString(targetBase).toUpperCase(Locale.ROOT);

        return new ConversionResponse(number, sourceBase, targetBase, converted);
    }

    private String validateAndNormalizeNumber(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Поле number не должно быть пустым.");
        }

        String normalized = value.trim();
        if (normalized.length() > MAX_NUMBER_LENGTH) {
            throw new IllegalArgumentException(
                    "Длина числа не должна превышать " + MAX_NUMBER_LENGTH + " символов."
            );
        }
        return normalized;
    }

    private int validateBase(Integer base, String parameterName) {
        if (base == null) {
            throw new IllegalArgumentException("Параметр " + parameterName + " не указан.");
        }
        if (base < MIN_BASE || base > MAX_BASE) {
            throw new IllegalArgumentException(
                    "Основание " + parameterName + " должно находиться в диапазоне от 2 до 16."
            );
        }
        return base;
    }

    private void validateDigits(String number, int sourceBase) {
        for (int i = 0; i < number.length(); i++) {
            char symbol = number.charAt(i);
            int digit;
            if (symbol >= '0' && symbol <= '9') {
                digit = symbol - '0';
            } else if (symbol >= 'A' && symbol <= 'F') {
                digit = symbol - 'A' + 10;
            } else if (symbol >= 'a' && symbol <= 'f') {
                digit = symbol - 'a' + 10;
            } else {
                digit = -1;
            }

            if (digit < 0) {
                throw new IllegalArgumentException(
                        "Недопустимый символ '" + symbol + "' в числе. Разрешены цифры 0-9 и буквы A-F."
                );
            }
            if (digit >= sourceBase) {
                throw new IllegalArgumentException(
                        "Цифра '" + symbol + "' недопустима для системы счисления с основанием "
                                + sourceBase + "."
                );
            }
        }
    }
}
