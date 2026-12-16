package ru.student.variant30.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.student.variant30.dto.ConversionRequest;
import ru.student.variant30.dto.ConversionResponse;
import ru.student.variant30.service.NumberConversionService;

@RestController
@RequestMapping("/api")
public class ConversionController {
    private static final Logger log = LoggerFactory.getLogger(ConversionController.class);
    private final NumberConversionService conversionService;

    public ConversionController(NumberConversionService conversionService) {
        this.conversionService = conversionService;
    }

    /** POST /api/convert — перевод числа между системами счисления с основаниями 2..16. */
    @PostMapping("/convert")
    public ResponseEntity<ConversionResponse> convert(@RequestBody ConversionRequest request) {
        ConversionResponse response = conversionService.convert(request);
        log.info("Перевод числа {} из системы с основанием {} в систему с основанием {}: {}",
                response.input(), response.sourceBase(), response.targetBase(), response.result());
        return ResponseEntity.ok(response);
    }
}
