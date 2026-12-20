package ru.student.variant30.playverse.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import ru.student.variant30.playverse.dto.ApiContracts;
import ru.student.variant30.playverse.dto.ApiDtos.*;
import ru.student.variant30.playverse.exception.AppException;
import ru.student.variant30.playverse.service.AuthService;
import ru.student.variant30.playverse.security.CurrentUser;
import ru.student.variant30.playverse.security.SecurityContextHolder;

import java.util.Optional;

@Validated
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    private Optional<CurrentUser> currentUser() {
        return SecurityContextHolder.get();
    }

    @PostMapping("/register")
    public ResponseEntity<ApiContracts.ApiResponse<RegisterResponse>> register(
            @Valid @RequestBody RegisterRequest req) {
        if (currentUser().isPresent()) {
            throw new AppException(AppException.ErrorCode.ALREADY_AUTHENTICATED);
        }
        RegisterResponse r = authService.register(req, currentUser());
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiContracts.ApiResponse<>(r));
    }

    @PostMapping("/confirm-email")
    public ResponseEntity<ApiContracts.ApiResponse<ConfirmEmailResponse>> confirmEmail(
            @Valid @RequestBody ConfirmEmailRequest req) {
        if (currentUser().isPresent()) {
            throw new AppException(AppException.ErrorCode.ALREADY_AUTHENTICATED);
        }
        ConfirmEmailResponse r = authService.confirmEmail(req, currentUser());
        return ResponseEntity.ok(new ApiContracts.ApiResponse<>(r));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiContracts.ApiResponse<LoginResponse>> login(
            @Valid @RequestBody LoginRequest req) {
        if (currentUser().isPresent()) {
            throw new AppException(AppException.ErrorCode.ALREADY_AUTHENTICATED);
        }
        LoginResponse r = authService.login(req, currentUser());
        return ResponseEntity.ok(new ApiContracts.ApiResponse<>(r));
    }

    @PostMapping("/password-reset")
    public ResponseEntity<ApiContracts.ApiResponse<PasswordResetResponse>> passwordReset(
            @Valid @RequestBody PasswordResetRequest req) {
        if (currentUser().isPresent()) {
            throw new AppException(AppException.ErrorCode.ALREADY_AUTHENTICATED);
        }
        PasswordResetResponse r = authService.passwordReset(req, currentUser());
        return ResponseEntity.ok(new ApiContracts.ApiResponse<>(r));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiContracts.ApiResponse<LogoutResponse>> logout() {
        CurrentUser u = SecurityContextHolder.requireAuthenticated();
        LogoutResponse r = authService.logout(u);
        return ResponseEntity.ok(new ApiContracts.ApiResponse<>(r));
    }
}
