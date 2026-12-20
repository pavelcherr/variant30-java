package ru.student.variant30.playverse.service;

import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.student.variant30.playverse.dto.ApiDtos.*;
import ru.student.variant30.playverse.entity.Account;
import ru.student.variant30.playverse.exception.AppException;
import ru.student.variant30.playverse.repository.AccountRepository;
import ru.student.variant30.playverse.security.CurrentUser;
import ru.student.variant30.playverse.security.SecurityContextHolder;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
@Transactional
public class AuthService {
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final AccountRepository accountRepository;

    public AuthService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public RegisterResponse register(RegisterRequest req, Optional<CurrentUser> currentUser) {
        if (currentUser.isPresent()) {
            throw new AppException(AppException.ErrorCode.ALREADY_AUTHENTICATED);
        }
        String email = req.email().trim().toLowerCase();
        validateEmail(email);
        validatePassword(req.password());
        validateFullName(req.fullName());
        if (accountRepository.existsByEmail(email)) {
            throw new AppException(AppException.ErrorCode.EMAIL_ALREADY_EXISTS);
        }
        Account a = new Account();
        a.setId(UUID.randomUUID());
        a.setEmail(email);
        a.setPasswordHash(BCrypt.hashpw(req.password(), BCrypt.gensalt(10)));
        a.setFullName(req.fullName().trim());
        a.setRole("USER");
        a.setEmailConfirmed(false);
        a.setIsLoggedIn(false);
        a.setIsBlocked(false);
        a.setCreatedAt(OffsetDateTime.now());
        a.setUpdatedAt(OffsetDateTime.now());
        accountRepository.save(a);
        return new RegisterResponse(a.getId(), a.getEmail());
    }

    public ConfirmEmailResponse confirmEmail(ConfirmEmailRequest req, Optional<CurrentUser> currentUser) {
        if (currentUser.isPresent()) {
            throw new AppException(AppException.ErrorCode.ALREADY_AUTHENTICATED);
        }
        String email = req.email().trim().toLowerCase();
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new AppException(AppException.ErrorCode.VALIDATION_ERROR, "Неверный формат email");
        }
        Account a = accountRepository.findByEmail(email)
                .orElseThrow(() -> new AppException(AppException.ErrorCode.ACCOUNT_NOT_FOUND));
        if (Boolean.TRUE.equals(a.getEmailConfirmed())) {
            throw new AppException(AppException.ErrorCode.EMAIL_ALREADY_CONFIRMED);
        }
        a.setEmailConfirmed(true);
        a.setUpdatedAt(OffsetDateTime.now());
        accountRepository.save(a);
        return new ConfirmEmailResponse(true);
    }

    public LoginResponse login(LoginRequest req, Optional<CurrentUser> currentUser) {
        if (currentUser.isPresent()) {
            throw new AppException(AppException.ErrorCode.ALREADY_AUTHENTICATED);
        }
        String email = req.email().trim().toLowerCase();
        if (email.isBlank() || req.password() == null || req.password().isBlank()) {
            throw new AppException(AppException.ErrorCode.VALIDATION_ERROR, "Требуются email и пароль");
        }
        Account a = accountRepository.findByEmail(email)
                .orElseThrow(() -> new AppException(AppException.ErrorCode.INVALID_CREDENTIALS));
        if (!BCrypt.checkpw(req.password(), a.getPasswordHash())) {
            throw new AppException(AppException.ErrorCode.INVALID_CREDENTIALS);
        }
        if (!Boolean.TRUE.equals(a.getEmailConfirmed())) {
            throw new AppException(AppException.ErrorCode.EMAIL_NOT_CONFIRMED);
        }
        if (Boolean.TRUE.equals(a.getIsBlocked())) {
            throw new AppException(AppException.ErrorCode.ACCOUNT_BLOCKED);
        }
        a.setIsLoggedIn(true);
        a.setUpdatedAt(OffsetDateTime.now());
        accountRepository.save(a);
        return new LoginResponse(a.getId(), a.getEmail(), a.getFullName(), a.getRole());
    }

    public PasswordResetResponse passwordReset(PasswordResetRequest req, Optional<CurrentUser> currentUser) {
        if (currentUser.isPresent()) {
            throw new AppException(AppException.ErrorCode.ALREADY_AUTHENTICATED);
        }
        String email = req.email().trim().toLowerCase();
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new AppException(AppException.ErrorCode.VALIDATION_ERROR, "Неверный формат email");
        }
        validatePassword(req.newPassword());
        Account a = accountRepository.findByEmail(email)
                .orElseThrow(() -> new AppException(AppException.ErrorCode.ACCOUNT_NOT_FOUND));
        if (!Boolean.TRUE.equals(a.getEmailConfirmed())) {
            throw new AppException(AppException.ErrorCode.EMAIL_NOT_CONFIRMED);
        }
        a.setPasswordHash(BCrypt.hashpw(req.newPassword(), BCrypt.gensalt(10)));
        a.setIsLoggedIn(false);
        a.setUpdatedAt(OffsetDateTime.now());
        accountRepository.save(a);
        return new PasswordResetResponse(true);
    }

    public LogoutResponse logout(CurrentUser currentUser) {
        Account a = accountRepository.findById(currentUser.id())
                .orElseThrow(() -> new AppException(AppException.ErrorCode.UNAUTHORIZED));
        if (!Boolean.TRUE.equals(a.getIsLoggedIn())) {
            throw new AppException(AppException.ErrorCode.UNAUTHORIZED);
        }
        a.setIsLoggedIn(false);
        a.setUpdatedAt(OffsetDateTime.now());
        accountRepository.save(a);
        SecurityContextHolder.clear();
        return new LogoutResponse(true);
    }

    public AccountProfile getProfile(CurrentUser currentUser) {
        Account a = accountRepository.findById(currentUser.id())
                .orElseThrow(() -> new AppException(AppException.ErrorCode.UNAUTHORIZED));
        return new AccountProfile(a.getId(), a.getEmail(), a.getFullName(), a.getRole(),
                a.getEmailConfirmed(), a.getIsBlocked());
    }

    private void validateEmail(String email) {
        if (email.isBlank() || email.length() > 320 || !EMAIL_PATTERN.matcher(email).matches()) {
            throw new AppException(AppException.ErrorCode.VALIDATION_ERROR, "Неверный формат email");
        }
    }

    private void validatePassword(String password) {
        if (password == null || password.length() < 8 || password.length() > 128) {
            throw new AppException(AppException.ErrorCode.VALIDATION_ERROR, "Пароль должен содержать от 8 до 128 символов");
        }
        boolean hasLetter = false, hasDigit = false;
        for (char c : password.toCharArray()) {
            if (Character.isLetter(c)) hasLetter = true;
            if (Character.isDigit(c)) hasDigit = true;
        }
        if (!hasLetter || !hasDigit) {
            throw new AppException(AppException.ErrorCode.VALIDATION_ERROR, "Пароль должен содержать хотя бы одну букву и одну цифру");
        }
    }

    private void validateFullName(String name) {
        if (name == null || name.trim().isBlank() || name.trim().length() > 200) {
            throw new AppException(AppException.ErrorCode.VALIDATION_ERROR, "Имя/никнейм должен содержать от 1 до 200 символов");
        }
    }
}
