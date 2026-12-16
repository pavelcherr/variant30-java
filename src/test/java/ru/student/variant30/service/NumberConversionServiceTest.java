package ru.student.variant30.service;

import org.junit.jupiter.api.Test;
import ru.student.variant30.dto.ConversionRequest;
import ru.student.variant30.dto.ConversionResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NumberConversionServiceTest {
    private final NumberConversionService service = new NumberConversionService();

    @Test
    void convertsHexadecimalToBinary() {
        ConversionResponse response = service.convert(new ConversionRequest("FF", 16, 2));
        assertEquals("11111111", response.result());
    }

    @Test
    void convertsBinaryToDecimal() {
        ConversionResponse response = service.convert(new ConversionRequest("101010", 2, 10));
        assertEquals("42", response.result());
    }

    @Test
    void convertsZero() {
        ConversionResponse response = service.convert(new ConversionRequest("0000", 2, 16));
        assertEquals("0", response.result());
    }

    @Test
    void acceptsLowercaseHexDigitsAndNormalizesInput() {
        ConversionResponse response = service.convert(new ConversionRequest("  ff  ", 16, 10));
        assertEquals("ff", response.input());
        assertEquals("255", response.result());
    }

    @Test
    void rejectsDigitOutsideSourceBase() {
        assertThrows(IllegalArgumentException.class,
                () -> service.convert(new ConversionRequest("102", 2, 10)));
    }

    @Test
    void rejectsBaseOutsideAllowedRange() {
        assertThrows(IllegalArgumentException.class,
                () -> service.convert(new ConversionRequest("10", 1, 10)));
    }

    @Test
    void rejectsNegativeNumber() {
        assertThrows(IllegalArgumentException.class,
                () -> service.convert(new ConversionRequest("-10", 2, 10)));
    }
}
