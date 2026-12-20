package ru.student.variant30.playverse.service;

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
public class UserService {
    private final AccountRepository accountRepository;

    public UserService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public List<UserDTO> listUsers(CurrentUser currentUser) {
        requireModeratorOrAdmin(currentUser);
        return accountRepository.findByRole("USER").stream()
                .map(this::toDto).collect(Collectors.toList());
    }

    public Optional<UserDTO> getUser(UUID id, CurrentUser currentUser) {
        requireModeratorOrAdmin(currentUser);
        return accountRepository.findById(id).map(this::toDto);
    }

    @Transactional
    public UserDTO patchUser(UUID id, PatchUserRequest req, CurrentUser currentUser) {
        requireModeratorOrAdmin(currentUser);
        Account a = accountRepository.findById(id)
                .orElseThrow(() -> new AppException(AppException.ErrorCode.RESOURCE_NOT_FOUND, "Игрок не найден"));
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

    private void requireModeratorOrAdmin(CurrentUser u) {
        if (!u.isModerator() && !u.isAdmin()) {
            throw new AppException(AppException.ErrorCode.FORBIDDEN);
        }
    }

    private UserDTO toDto(Account a) {
        return new UserDTO(a.getId(), a.getEmail(), a.getFullName(), a.getRole(),
                a.getEmailConfirmed(), a.getIsLoggedIn(), a.getIsBlocked());
    }
}
