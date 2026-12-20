package ru.student.variant30.playverse.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import ru.student.variant30.playverse.dto.ApiContracts;

import java.util.List;
import java.util.stream.Collectors;

@RestControllerAdvice
public class PlayVerseExceptionHandler {

    @ExceptionHandler(AppException.class)
    public ResponseEntity<ApiContracts.ApiErrorResponse> handleApp(AppException ex, WebRequest request) {
        ApiContracts.ApiErrorResponse body = ApiContracts.toErrorResponse(ex);
        return ResponseEntity.status(ex.getHttpStatus()).body(body);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiContracts.ApiErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        List<ApiContracts.ErrorDetail> details = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> new ApiContracts.ErrorDetail(fe.getField(), fe.getDefaultMessage()))
                .collect(Collectors.toList());
        ApiContracts.ApiErrorResponse body = new ApiContracts.ApiErrorResponse(
                new ApiContracts.ErrorBody(AppException.ErrorCode.VALIDATION_ERROR.code(),
                        AppException.ErrorCode.VALIDATION_ERROR.defaultMessage(), details));
        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiContracts.ApiErrorResponse> handleIllegal(IllegalArgumentException ex) {
        ApiContracts.ApiErrorResponse body = new ApiContracts.ApiErrorResponse(
                new ApiContracts.ErrorBody(AppException.ErrorCode.VALIDATION_ERROR.code(),
                        AppException.ErrorCode.VALIDATION_ERROR.defaultMessage(),
                        List.of(new ApiContracts.ErrorDetail("request", ex.getMessage()))));
        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiContracts.ApiErrorResponse> handleGeneric(Exception ex) {
        ApiContracts.ApiErrorResponse body = new ApiContracts.ApiErrorResponse(
                new ApiContracts.ErrorBody("INTERNAL_ERROR",
                        "Внутренняя ошибка сервера", List.of()));
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }
}
