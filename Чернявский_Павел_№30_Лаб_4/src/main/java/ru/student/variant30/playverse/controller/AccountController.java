package ru.student.variant30.playverse.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.student.variant30.playverse.dto.ApiContracts;
import ru.student.variant30.playverse.dto.ApiDtos.AccountProfile;
import ru.student.variant30.playverse.security.CurrentUser;
import ru.student.variant30.playverse.security.SecurityContextHolder;
import ru.student.variant30.playverse.service.AuthService;

@RestController
@RequestMapping("/api/v1")
public class AccountController {
    private final AuthService authService;

    public AccountController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/account")
    public ResponseEntity<ApiContracts.ApiResponse<AccountProfile>> account() {
        CurrentUser u = SecurityContextHolder.requireAuthenticated();
        AccountProfile r = authService.getProfile(u);
        return ResponseEntity.ok(new ApiContracts.ApiResponse<>(r));
    }
}
