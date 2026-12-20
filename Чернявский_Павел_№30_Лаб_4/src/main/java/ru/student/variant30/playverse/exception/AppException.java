package ru.student.variant30.playverse.exception;

import org.springframework.http.HttpStatus;
import java.util.List;
import java.util.Collections;


public class AppException extends RuntimeException {
    private final ErrorCode errorCode;
    private final List<ErrorDetail> details;
    private final String messageOverride;

    public AppException(ErrorCode errorCode) {
        this(errorCode, errorCode.defaultMessage(), Collections.emptyList());
    }

    public AppException(ErrorCode errorCode, String message) {
        this(errorCode, message, Collections.emptyList());
    }

    public AppException(ErrorCode errorCode, List<ErrorDetail> details) {
        this(errorCode, errorCode.defaultMessage(), details);
    }

    public AppException(ErrorCode errorCode, String message, List<ErrorDetail> details) {
        super(message);
        this.errorCode = errorCode;
        this.messageOverride = message;
        this.details = details;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }

    public String getCode() {
        return errorCode.code();
    }

    public HttpStatus getHttpStatus() {
        return errorCode.httpStatus();
    }

    public List<ErrorDetail> getDetails() {
        return details;
    }

    public String getMessageOverride() {
        return messageOverride;
    }

    public record ErrorDetail(String field, String message) {}

    public enum ErrorCode {
        VALIDATION_ERROR(HttpStatus.BAD_REQUEST, "Переданные данные не прошли проверку"),
        INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, "Email или пароль неверны"),
        UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "Требуется авторизация"),
        ALREADY_AUTHENTICATED(HttpStatus.FORBIDDEN, "Учётная запись уже авторизована"),
        EMAIL_NOT_CONFIRMED(HttpStatus.FORBIDDEN, "Email ещё не подтверждён"),
        ACCOUNT_BLOCKED(HttpStatus.FORBIDDEN, "Учётная запись заблокирована"),
        FORBIDDEN(HttpStatus.FORBIDDEN, "Недостаточно прав"),
        ACCOUNT_NOT_FOUND(HttpStatus.NOT_FOUND, "Учётная запись не найдена"),
        RESOURCE_NOT_FOUND(HttpStatus.NOT_FOUND, "Ресурс не найден"),
        EMAIL_ALREADY_EXISTS(HttpStatus.CONFLICT, "Email уже зарегистрирован"),
        EMAIL_ALREADY_CONFIRMED(HttpStatus.CONFLICT, "Email уже подтверждён"),
        CONFLICT(HttpStatus.CONFLICT, "Конфликт бизнес-логики"),
        TOO_MANY_REQUESTS(HttpStatus.TOO_MANY_REQUESTS, "Превышен лимит запросов");

        private final HttpStatus httpStatus;
        private final String defaultMessage;

        ErrorCode(HttpStatus httpStatus, String defaultMessage) {
            this.httpStatus = httpStatus;
            this.defaultMessage = defaultMessage;
        }

        public HttpStatus httpStatus() { return httpStatus; }
        public String defaultMessage() { return defaultMessage; }
        public String code() { return name(); }
    }
}
