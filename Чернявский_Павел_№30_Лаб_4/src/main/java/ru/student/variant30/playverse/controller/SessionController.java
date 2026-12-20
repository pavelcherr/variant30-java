package ru.student.variant30.playverse.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import ru.student.variant30.playverse.dto.ApiContracts;
import ru.student.variant30.playverse.dto.ApiDtos.*;
import ru.student.variant30.playverse.exception.AppException;
import ru.student.variant30.playverse.security.CurrentUser;
import ru.student.variant30.playverse.security.SecurityContextHolder;
import ru.student.variant30.playverse.service.SessionService;

import java.util.Map;
import java.util.UUID;

@Validated
@RestController
@RequestMapping("/api/v1/sessions")
public class SessionController {
    private final SessionService sessionService;

    public SessionController(SessionService sessionService) {
        this.sessionService = sessionService;
    }

    @PostMapping
    public ResponseEntity<ApiContracts.ApiResponse<?>> start(
            @RequestHeader("X-User-Id") String xUserId,
            @Valid @RequestBody StartSessionRequest req) {
        CurrentUser u = requireUser(xUserId, "USER");
        SessionDTO r = sessionService.startSession(req, u);
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiContracts.ApiResponse<>(r));
    }

    @PostMapping("/{id}/finish")
    public ResponseEntity<ApiContracts.ApiResponse<?>> finish(
            @RequestHeader("X-User-Id") String xUserId,
            @PathVariable UUID id) {
        CurrentUser u = requireUser(xUserId, "USER");
        FinishSessionResult r = sessionService.finishSession(id, u);
        return ResponseEntity.ok(new ApiContracts.ApiResponse<>(r));
    }

    @GetMapping
    public ResponseEntity<ApiContracts.ApiResponse<?>> list() {
        CurrentUser u = SecurityContextHolder.requireRole("USER", "MODERATOR", "ADMIN");
        return ResponseEntity.ok(new ApiContracts.ApiResponse<>(sessionService.listSessions(u)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiContracts.ApiResponse<?>> get(@PathVariable UUID id) {
        CurrentUser u = SecurityContextHolder.requireRole("USER", "MODERATOR", "ADMIN");
        if (sessionService.getSession(id, u).isEmpty()) {
            return ResponseEntity.ok(new ApiContracts.ApiResponse<>(Map.of()));
        }
        return ResponseEntity.ok(new ApiContracts.ApiResponse<>(sessionService.getSession(id, u).get()));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiContracts.ApiResponse<?>> patch(
            @RequestHeader("X-User-Id") String xUserId,
            @PathVariable UUID id,
            @RequestBody PatchSessionRequest req) {
        CurrentUser u = requireUser(xUserId, "MODERATOR", "ADMIN");
        SessionDTO r = sessionService.patchSession(id, req, u);
        return ResponseEntity.ok(new ApiContracts.ApiResponse<>(r));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiContracts.ApiResponse<?>> delete(
            @RequestHeader("X-User-Id") String xUserId,
            @PathVariable UUID id) {
        CurrentUser u = requireUser(xUserId, "ADMIN");
        sessionService.deleteSession(id, u);
        return ResponseEntity.ok(new ApiContracts.ApiResponse<>(Map.of()));
    }

    private CurrentUser requireUser(String xUserId, String... allowedRoles) {
        if (xUserId == null || xUserId.isBlank()) {
            throw new AppException(AppException.ErrorCode.UNAUTHORIZED);
        }
        return SecurityContextHolder.requireRole(allowedRoles);
    }
}
