package ru.student.variant30.playverse.service;

import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.student.variant30.playverse.dto.ApiDtos.*;
import ru.student.variant30.playverse.entity.Account;
import ru.student.variant30.playverse.exception.AppException;
import ru.student.variant30.playverse.repository.AccountRepository;
import ru.student.variant30.playverse.security.CurrentUser;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ModeratorService {
    private final AccountRepository accountRepository;

    public ModeratorService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public List<UserDTO> listModerators(CurrentUser currentUser) {
        requireAdmin(currentUser);
        return accountRepository.findByRole("MODERATOR").stream()
                .map(this::toDto).collect(Collectors.toList());
    }

    public Optional<UserDTO> getModerator(UUID id, CurrentUser currentUser) {
        requireAdmin(currentUser);
        return accountRepository.findById(id).map(this::toDto);
    }

    @Transactional
    public UserDTO createModerator(CreateModeratorRequest req, CurrentUser currentUser) {
        requireAdmin(currentUser);
        String email = req.email().trim().toLowerCase();
        if (!email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new AppException(AppException.ErrorCode.VALIDATION_ERROR, "Неверный формат email");
        }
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
        a.setRole("MODERATOR");
        a.setEmailConfirmed(true);
        a.setIsLoggedIn(false);
        a.setIsBlocked(false);
        a.setCreatedAt(OffsetDateTime.now());
        a.setUpdatedAt(OffsetDateTime.now());
        accountRepository.save(a);
        return toDto(a);
    }

    @Transactional
    public UserDTO patchModerator(UUID id, PatchModeratorRequest req, CurrentUser currentUser) {
        requireAdmin(currentUser);
        Account a = accountRepository.findById(id)
                .orElseThrow(() -> new AppException(AppException.ErrorCode.RESOURCE_NOT_FOUND, "Модератор не найден"));
        if (req.fullName() != null) {
            String name = req.fullName().trim();
            if (name.isBlank()) throw new AppException(AppException.ErrorCode.VALIDATION_ERROR, "Имя не может быть пустым");
            a.setFullName(name);
        }
        if (req.isBlocked() != null) a.setIsBlocked(req.isBlocked());
        a.setUpdatedAt(OffsetDateTime.now());
        accountRepository.save(a);
        return toDto(a);
    }

    private void requireAdmin(CurrentUser u) {
        if (!u.isAdmin()) {
            throw new AppException(AppException.ErrorCode.FORBIDDEN);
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
            throw new AppException(AppException.ErrorCode.VALIDATION_ERROR, "Имя должно содержать от 1 до 200 символов");
        }
    }

    private UserDTO toDto(Account a) {
        return new UserDTO(a.getId(), a.getEmail(), a.getFullName(), a.getRole(),
                a.getEmailConfirmed(), a.getIsLoggedIn(), a.getIsBlocked());
    }
}
