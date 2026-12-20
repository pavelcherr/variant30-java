package ru.student.variant30.playverse.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.student.variant30.playverse.dto.ApiContracts;
import ru.student.variant30.playverse.dto.ApiDtos.*;
import ru.student.variant30.playverse.exception.AppException;
import ru.student.variant30.playverse.security.CurrentUser;
import ru.student.variant30.playverse.security.SecurityContextHolder;
import ru.student.variant30.playverse.service.UserService;

import java.util.Map;
import java.util.UUID;

@Validated
@RestController
@RequestMapping("/api/v1/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<ApiContracts.ApiResponse<?>> list() {
        CurrentUser u = SecurityContextHolder.requireRole("MODERATOR", "ADMIN");
        return ResponseEntity.ok(new ApiContracts.ApiResponse<>(userService.listUsers(u)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiContracts.ApiResponse<?>> get(@PathVariable UUID id) {
        CurrentUser u = SecurityContextHolder.requireRole("MODERATOR", "ADMIN");
        if (userService.getUser(id, u).isEmpty()) {
            return ResponseEntity.ok(new ApiContracts.ApiResponse<>(Map.of()));
        }
        return ResponseEntity.ok(new ApiContracts.ApiResponse<>(userService.getUser(id, u).get()));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiContracts.ApiResponse<?>> patch(
            @RequestHeader("X-User-Id") String xUserId,
            @PathVariable UUID id,
            @RequestBody PatchUserRequest req) {
        CurrentUser u = requireUser(xUserId, "MODERATOR", "ADMIN");
        UserDTO r = userService.patchUser(id, req, u);
        return ResponseEntity.ok(new ApiContracts.ApiResponse<>(r));
    }

    private CurrentUser requireUser(String xUserId, String... allowedRoles) {
        if (xUserId == null || xUserId.isBlank()) {
            throw new AppException(AppException.ErrorCode.UNAUTHORIZED);
        }
        return SecurityContextHolder.requireRole(allowedRoles);
    }
}
