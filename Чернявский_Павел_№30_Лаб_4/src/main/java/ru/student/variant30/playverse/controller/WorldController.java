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
import ru.student.variant30.playverse.service.WorldService;

import java.util.Map;
import java.util.UUID;

@Validated
@RestController
@RequestMapping("/api/v1/worlds")
public class WorldController {
    private final WorldService worldService;

    public WorldController(WorldService worldService) {
        this.worldService = worldService;
    }

    @GetMapping
    public ResponseEntity<ApiContracts.ApiResponse<?>> list() {
        return ResponseEntity.ok(new ApiContracts.ApiResponse<>(worldService.listWorlds()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiContracts.ApiResponse<?>> get(@PathVariable UUID id) {
        if (worldService.getWorld(id).isEmpty()) {
            return ResponseEntity.ok(new ApiContracts.ApiResponse<>(Map.of()));
        }
        return ResponseEntity.ok(new ApiContracts.ApiResponse<>(worldService.getWorld(id).get()));
    }

    @PostMapping
    public ResponseEntity<ApiContracts.ApiResponse<?>> create(
            @RequestHeader("X-User-Id") String xUserId,
            @Valid @RequestBody CreateWorldRequest req) {
        CurrentUser u = requireUser(xUserId, "ADMIN");
        WorldDTO r = worldService.createWorld(req, u);
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiContracts.ApiResponse<>(r));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiContracts.ApiResponse<?>> patch(
            @RequestHeader("X-User-Id") String xUserId,
            @PathVariable UUID id,
            @RequestBody PatchWorldRequest req) {
        CurrentUser u = requireUser(xUserId, "ADMIN");
        WorldDTO r = worldService.patchWorld(id, req, u);
        return ResponseEntity.ok(new ApiContracts.ApiResponse<>(r));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiContracts.ApiResponse<?>> status(
            @RequestHeader("X-User-Id") String xUserId,
            @PathVariable UUID id,
            @Valid @RequestBody PatchWorldStatusRequest req) {
        CurrentUser u = requireUser(xUserId, "MODERATOR", "ADMIN");
        WorldDTO r = worldService.patchWorldStatus(id, req, u);
        return ResponseEntity.ok(new ApiContracts.ApiResponse<>(r));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiContracts.ApiResponse<?>> delete(
            @RequestHeader("X-User-Id") String xUserId,
            @PathVariable UUID id) {
        CurrentUser u = requireUser(xUserId, "ADMIN");
        worldService.deleteWorld(id, u);
        return ResponseEntity.ok(new ApiContracts.ApiResponse<>(Map.of()));
    }

    private CurrentUser requireUser(String xUserId, String... allowedRoles) {
        if (xUserId == null || xUserId.isBlank()) {
            throw new AppException(AppException.ErrorCode.UNAUTHORIZED);
        }
        CurrentUser u = SecurityContextHolder.requireRole(allowedRoles);
        return u;
    }
}
