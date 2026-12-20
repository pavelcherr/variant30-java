package ru.student.variant30.playverse.dto;

import ru.student.variant30.playverse.exception.AppException;

import java.util.List;
import java.util.stream.Collectors;

public class ApiContracts {

    public record ApiResponse<T>(T data) {}

    public record ErrorDetail(String field, String message) {}

    public record ErrorBody(String code, String message, List<ErrorDetail> details) {}

    public record ApiErrorResponse(ErrorBody error) {}

    public static ApiErrorResponse toErrorResponse(AppException ex) {
        List<ApiContracts.ErrorDetail> details;
        if (ex.getDetails() == null) {
            details = List.of();
        } else {
            details = ex.getDetails().stream()
                    .map(d -> new ApiContracts.ErrorDetail(d.field(), d.message()))
                    .collect(Collectors.toList());
        }
        return new ApiErrorResponse(new ErrorBody(ex.getCode(), ex.getMessageOverride(), details));
    }
}
