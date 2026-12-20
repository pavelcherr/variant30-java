package ru.student.variant30.playverse.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.student.variant30.playverse.dto.ApiDtos.*;
import ru.student.variant30.playverse.entity.Account;
import ru.student.variant30.playverse.entity.GameCharacter;
import ru.student.variant30.playverse.entity.GameWorld;
import ru.student.variant30.playverse.exception.AppException;
import ru.student.variant30.playverse.repository.AccountRepository;
import ru.student.variant30.playverse.repository.GameCharacterRepository;
import ru.student.variant30.playverse.repository.GameSessionRepository;
import ru.student.variant30.playverse.repository.GameWorldRepository;
import ru.student.variant30.playverse.security.CurrentUser;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class CharacterService {
    private final GameCharacterRepository characterRepository;
    private final GameWorldRepository worldRepository;
    private final AccountRepository accountRepository;
    private final GameSessionRepository sessionRepository;

    public CharacterService(GameCharacterRepository characterRepository,
                            GameWorldRepository worldRepository,
                            AccountRepository accountRepository,
                            GameSessionRepository sessionRepository) {
        this.characterRepository = characterRepository;
        this.worldRepository = worldRepository;
        this.accountRepository = accountRepository;
        this.sessionRepository = sessionRepository;
    }

    public List<CharacterDTO> listCharacters(CurrentUser currentUser, UUID worldId, String statusCode) {
        List<GameCharacter> list;
        if (currentUser.isPlayer()) {
            list = characterRepository.findByUserId(currentUser.id());
        } else {
            list = characterRepository.findAll();
        }
        return list.stream()
                .filter(c -> worldId == null || c.getWorldId().equals(worldId))
                .filter(c -> statusCode == null || c.getStatusCode().equals(statusCode))
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public Optional<CharacterDTO> getCharacter(UUID id, CurrentUser currentUser) {
        Optional<GameCharacter> opt = characterRepository.findById(id);
        if (opt.isEmpty()) return Optional.empty();
        GameCharacter c = opt.get();
        if (currentUser.isPlayer() && !c.getUserId().equals(currentUser.id())) {
            return Optional.empty();
        }
        return Optional.of(toDto(c));
    }

    @Transactional
    public CharacterDTO createCharacter(CreateCharacterRequest req, CurrentUser currentUser) {
        if (!currentUser.isPlayer()) {
            throw new AppException(AppException.ErrorCode.FORBIDDEN);
        }
        Account acc = accountRepository.findById(currentUser.id())
                .orElseThrow(() -> new AppException(AppException.ErrorCode.ACCOUNT_NOT_FOUND));
        if (Boolean.TRUE.equals(acc.getIsBlocked())) {
            throw new AppException(AppException.ErrorCode.ACCOUNT_BLOCKED);
        }
        GameWorld world = worldRepository.findById(req.worldId())
                .orElseThrow(() -> new AppException(AppException.ErrorCode.RESOURCE_NOT_FOUND, "Игровой мир не найден"));
        if (characterRepository.existsByNickname(req.nickname().trim())) {
            throw new AppException(AppException.ErrorCode.CONFLICT, "Никнейм персонажа уже занят");
        }
        GameCharacter c = new GameCharacter();
        c.setId(UUID.randomUUID());
        c.setUserId(currentUser.id());
        c.setWorldId(req.worldId());
        c.setNickname(req.nickname().trim());
        c.setClassName(req.className().trim());
        c.setLevel(1);
        c.setExperience(0);
        c.setStatusCode("ACTIVE");
        c.setCreatedAt(OffsetDateTime.now());
        c.setUpdatedAt(OffsetDateTime.now());
        characterRepository.save(c);
        return toDto(c);
    }

    @Transactional
    public CharacterDTO patchCharacter(UUID id, PatchCharacterRequest req, CurrentUser currentUser) {
        if (!currentUser.isModerator() && !currentUser.isAdmin()) {
            throw new AppException(AppException.ErrorCode.FORBIDDEN);
        }
        GameCharacter c = characterRepository.findById(id)
                .orElseThrow(() -> new AppException(AppException.ErrorCode.RESOURCE_NOT_FOUND));
        if (req.nickname() != null) {
            String nick = req.nickname().trim();
            if (nick.isBlank()) throw new AppException(AppException.ErrorCode.VALIDATION_ERROR, "Никнейм не может быть пустым");
            characterRepository.findByNickname(nick).ifPresent(existing -> {
                if (!existing.getId().equals(id)) throw new AppException(AppException.ErrorCode.CONFLICT, "Никнейм уже занят");
            });
            c.setNickname(nick);
        }
        if (req.className() != null) c.setClassName(req.className().trim());
        if (req.statusCode() != null) {
            if (!"ACTIVE".equals(req.statusCode()) && !"BLOCKED".equals(req.statusCode())) {
                throw new AppException(AppException.ErrorCode.VALIDATION_ERROR, "Статус персонажа должен быть ACTIVE или BLOCKED");
            }
            c.setStatusCode(req.statusCode());
        }
        c.setUpdatedAt(OffsetDateTime.now());
        characterRepository.save(c);
        return toDto(c);
    }

    @Transactional
    public void deleteCharacter(UUID id, CurrentUser currentUser) {
        GameCharacter c = characterRepository.findById(id)
                .orElseThrow(() -> new AppException(AppException.ErrorCode.RESOURCE_NOT_FOUND));
        if (currentUser.isPlayer() && !c.getUserId().equals(currentUser.id())) {
            throw new AppException(AppException.ErrorCode.FORBIDDEN);
        }
        boolean active = sessionRepository.findActiveByCharacterId(c.getId()).isPresent();
        if (active) {
            throw new AppException(AppException.ErrorCode.CONFLICT, "У персонажа есть активная сессия, удаление невозможно");
        }
        characterRepository.delete(c);
    }

    private CharacterDTO toDto(GameCharacter c) {
        return new CharacterDTO(c.getId(), c.getUserId(), c.getWorldId(), c.getNickname(),
                c.getClassName(), c.getLevel(), c.getExperience(), c.getStatusCode(),
                c.getCreatedAt(), c.getUpdatedAt());
    }
}
