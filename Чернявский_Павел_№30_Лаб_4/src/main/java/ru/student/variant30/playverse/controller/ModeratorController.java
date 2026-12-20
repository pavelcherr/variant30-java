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
import ru.student.variant30.playverse.service.ModeratorService;

import java.util.Map;
import java.util.UUID;

@Validated
@RestController
@RequestMapping("/api/v1/moderators")
public class ModeratorController {
    private final ModeratorService moderatorService;

    public ModeratorController(ModeratorService moderatorService) {
        this.moderatorService = moderatorService;
    }

    @GetMapping
    public ResponseEntity<ApiContracts.ApiResponse<?>> list() {
        CurrentUser u = SecurityContextHolder.requireRole("ADMIN");
        return ResponseEntity.ok(new ApiContracts.ApiResponse<>(moderatorService.listModerators(u)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiContracts.ApiResponse<?>> get(@PathVariable UUID id) {
        CurrentUser u = SecurityContextHolder.requireRole("ADMIN");
        if (moderatorService.getModerator(id, u).isEmpty()) {
            return ResponseEntity.ok(new ApiContracts.ApiResponse<>(Map.of()));
        }
        return ResponseEntity.ok(new ApiContracts.ApiResponse<>(moderatorService.getModerator(id, u).get()));
    }

    @PostMapping
    public ResponseEntity<ApiContracts.ApiResponse<?>> create(
            @RequestHeader("X-User-Id") String xUserId,
            @Valid @RequestBody CreateModeratorRequest req) {
        CurrentUser u = requireUser(xUserId, "ADMIN");
        UserDTO r = moderatorService.createModerator(req, u);
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiContracts.ApiResponse<>(r));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiContracts.ApiResponse<?>> patch(
            @RequestHeader("X-User-Id") String xUserId,
            @PathVariable UUID id,
            @RequestBody PatchModeratorRequest req) {
        CurrentUser u = requireUser(xUserId, "ADMIN");
        UserDTO r = moderatorService.patchModerator(id, req, u);
        return ResponseEntity.ok(new ApiContracts.ApiResponse<>(r));
    }

    private CurrentUser requireUser(String xUserId, String... allowedRoles) {
        if (xUserId == null || xUserId.isBlank()) {
            throw new AppException(AppException.ErrorCode.UNAUTHORIZED);
        }
        return SecurityContextHolder.requireRole(allowedRoles);
    }
}
