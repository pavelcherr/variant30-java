package ru.student.variant30.playverse.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public class ApiDtos {

    public record RegisterRequest(
            @Email @NotBlank String email,
            @NotBlank @Size(min = 8, max = 128) String password,
            @NotBlank @Size(min = 1, max = 200) String fullName) {}

    public record ConfirmEmailRequest(@Email @NotBlank String email) {}

    public record LoginRequest(@Email @NotBlank String email, @NotBlank String password) {}

    public record PasswordResetRequest(@Email @NotBlank String email,
                                       @NotBlank @Size(min = 8, max = 128) String newPassword) {}

    public record RegisterResponse(UUID accountId, String email) {}
    public record ConfirmEmailResponse(Boolean emailConfirmed) {}
    public record LoginResponse(UUID id, String email, String fullName, String role) {}
    public record PasswordResetResponse(Boolean passwordChanged) {}
    public record LogoutResponse(Boolean loggedOut) {}

    public record AccountProfile(UUID id, String email, String fullName, String role,
                                 Boolean emailConfirmed, Boolean isBlocked) {}

    public record StatusItem(String code, String title, Integer sortOrder) {}

    public record WorldDTO(UUID id, String name, String region, Integer capacity,
                           String accessType, BigDecimal expMultiplier, String statusCode,
                           Integer onlinePlayersCount, OffsetDateTime createdAt, OffsetDateTime updatedAt) {}

    public record CreateWorldRequest(
            @NotBlank @Size(max = 100) String name,
            @NotBlank @Size(max = 50) String region,
            @NotNull @Min(1) Integer capacity,
            @NotNull String accessType,
            @NotNull @DecimalMin(value = "0", inclusive = false) BigDecimal expMultiplier,
            @NotNull String statusCode) {}

    public record PatchWorldRequest(
            @Size(max = 100) String name,
            @Size(max = 50) String region,
            @Min(1) Integer capacity,
            String accessType,
            @DecimalMin(value = "0", inclusive = false) BigDecimal expMultiplier,
            String statusCode) {}

    public record PatchWorldStatusRequest(@NotNull String statusCode) {}

    public record CharacterDTO(UUID id, UUID userId, UUID worldId, String nickname,
                               String className, Integer level, Integer experience,
                               String statusCode, OffsetDateTime createdAt, OffsetDateTime updatedAt) {}

    public record CreateCharacterRequest(
            @NotNull UUID worldId,
            @NotBlank @Size(min = 1, max = 50) String nickname,
            @NotBlank @Size(max = 50) String className) {}

    public record PatchCharacterRequest(
            @Size(min = 1, max = 50) String nickname,
            @Size(max = 50) String className,
            String statusCode) {}

    public record SessionDTO(UUID id, UUID userId, UUID characterId, UUID worldId,
                             OffsetDateTime startedAt, OffsetDateTime endedAt,
                             Integer durationMinutes, Integer earnedExp,
                             String statusCode, OffsetDateTime createdAt, OffsetDateTime updatedAt) {}

    public record StartSessionRequest(@NotNull UUID characterId) {}

    public record PatchSessionRequest(String statusCode, @Min(0) Integer earnedExp) {}

    public record FinishSessionResult(Integer durationMinutes, Integer earnedExp, Integer level) {}

    public record UserDTO(UUID id, String email, String fullName, String role,
                          Boolean emailConfirmed, Boolean isLoggedIn, Boolean isBlocked) {}

    public record PatchUserRequest(@Size(max = 200) String fullName, Boolean isBlocked) {}

    public record CreateModeratorRequest(
            @Email @NotBlank String email,
            @NotBlank @Size(min = 8, max = 128) String password,
            @NotBlank @Size(min = 1, max = 200) String fullName) {}

    public record PatchModeratorRequest(@Size(max = 200) String fullName, Boolean isBlocked) {}
}
