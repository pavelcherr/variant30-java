package ru.student.variant30.playverse.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import ru.student.variant30.playverse.dto.ApiContracts;
import ru.student.variant30.playverse.dto.ApiDtos.*;
import ru.student.variant30.playverse.exception.AppException;
import ru.student.variant30.playverse.security.CurrentUser;
import ru.student.variant30.playverse.security.SecurityContextHolder;
import ru.student.variant30.playverse.service.CharacterService;

import java.util.Map;
import java.util.UUID;

@Validated
@RestController
@RequestMapping("/api/v1/characters")
public class CharacterController {
    private final CharacterService characterService;

    public CharacterController(CharacterService characterService) {
        this.characterService = characterService;
    }

    @GetMapping
    public ResponseEntity<ApiContracts.ApiResponse<?>> list(
            @RequestParam(required = false) UUID worldId,
            @RequestParam(required = false) String statusCode) {
        CurrentUser u = SecurityContextHolder.requireRole("USER", "MODERATOR", "ADMIN");
        return ResponseEntity.ok(new ApiContracts.ApiResponse<>(
                characterService.listCharacters(u, worldId, statusCode)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiContracts.ApiResponse<?>> get(@PathVariable UUID id) {
        CurrentUser u = SecurityContextHolder.requireRole("USER", "MODERATOR", "ADMIN");
        if (characterService.getCharacter(id, u).isEmpty()) {
            return ResponseEntity.ok(new ApiContracts.ApiResponse<>(Map.of()));
        }
        return ResponseEntity.ok(new ApiContracts.ApiResponse<>(characterService.getCharacter(id, u).get()));
    }

    @PostMapping
    public ResponseEntity<ApiContracts.ApiResponse<?>> create(
            @RequestHeader("X-User-Id") String xUserId,
            @Valid @RequestBody CreateCharacterRequest req) {
        CurrentUser u = requireUser(xUserId, "USER");
        CharacterDTO r = characterService.createCharacter(req, u);
        return ResponseEntity.status(org.springframework.http.HttpStatus.CREATED)
                .body(new ApiContracts.ApiResponse<>(r));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiContracts.ApiResponse<?>> patch(
            @RequestHeader("X-User-Id") String xUserId,
            @PathVariable UUID id,
            @RequestBody PatchCharacterRequest req) {
        CurrentUser u = requireUser(xUserId, "MODERATOR", "ADMIN");
        CharacterDTO r = characterService.patchCharacter(id, req, u);
        return ResponseEntity.ok(new ApiContracts.ApiResponse<>(r));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiContracts.ApiResponse<?>> delete(
            @RequestHeader("X-User-Id") String xUserId,
            @PathVariable UUID id) {
        CurrentUser u = requireUser(xUserId, "USER", "ADMIN");
        characterService.deleteCharacter(id, u);
        return ResponseEntity.ok(new ApiContracts.ApiResponse<>(Map.of()));
    }

    private CurrentUser requireUser(String xUserId, String... allowedRoles) {
        if (xUserId == null || xUserId.isBlank()) {
            throw new AppException(AppException.ErrorCode.UNAUTHORIZED);
        }
        return SecurityContextHolder.requireRole(allowedRoles);
    }
}
