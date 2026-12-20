package ru.student.variant30.playverse.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.student.variant30.playverse.dto.ApiDtos.*;
import ru.student.variant30.playverse.entity.Account;
import ru.student.variant30.playverse.entity.GameCharacter;
import ru.student.variant30.playverse.entity.GameSession;
import ru.student.variant30.playverse.entity.GameWorld;
import ru.student.variant30.playverse.exception.AppException;
import ru.student.variant30.playverse.repository.AccountRepository;
import ru.student.variant30.playverse.repository.GameCharacterRepository;
import ru.student.variant30.playverse.repository.GameSessionRepository;
import ru.student.variant30.playverse.repository.GameWorldRepository;
import ru.student.variant30.playverse.security.CurrentUser;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class SessionService {
    private final GameSessionRepository sessionRepository;
    private final GameCharacterRepository characterRepository;
    private final GameWorldRepository worldRepository;
    private final AccountRepository accountRepository;

    public SessionService(GameSessionRepository sessionRepository,
                          GameCharacterRepository characterRepository,
                          GameWorldRepository worldRepository,
                          AccountRepository accountRepository) {
        this.sessionRepository = sessionRepository;
        this.characterRepository = characterRepository;
        this.worldRepository = worldRepository;
        this.accountRepository = accountRepository;
    }

    public List<SessionDTO> listSessions(CurrentUser currentUser) {
        List<GameSession> list = currentUser.isPlayer()
                ? sessionRepository.findByUserId(currentUser.id())
                : sessionRepository.findAll();
        return list.stream().map(this::toDto).collect(Collectors.toList());
    }

    public Optional<SessionDTO> getSession(UUID id, CurrentUser currentUser) {
        Optional<GameSession> opt = sessionRepository.findById(id);
        if (opt.isEmpty()) return Optional.empty();
        GameSession s = opt.get();
        if (currentUser.isPlayer() && !s.getUserId().equals(currentUser.id())) {
            return Optional.empty();
        }
        return Optional.of(toDto(s));
    }

    @Transactional
    public SessionDTO startSession(StartSessionRequest req, CurrentUser currentUser) {
        if (!currentUser.isPlayer()) {
            throw new AppException(AppException.ErrorCode.FORBIDDEN);
        }
        Account acc = accountRepository.findById(currentUser.id())
                .orElseThrow(() -> new AppException(AppException.ErrorCode.ACCOUNT_NOT_FOUND));
        if (Boolean.TRUE.equals(acc.getIsBlocked())) {
            throw new AppException(AppException.ErrorCode.ACCOUNT_BLOCKED);
        }
        GameCharacter character = characterRepository.findById(req.characterId())
                .orElseThrow(() -> new AppException(AppException.ErrorCode.RESOURCE_NOT_FOUND, "Персонаж не найден"));
        if (!character.getUserId().equals(currentUser.id())) {
            throw new AppException(AppException.ErrorCode.FORBIDDEN, "Персонаж принадлежит другому игроку");
        }
        if (!"ACTIVE".equals(character.getStatusCode())) {
            throw new AppException(AppException.ErrorCode.CONFLICT, "Персонаж заблокирован");
        }
        GameWorld world = worldRepository.findById(character.getWorldId())
                .orElseThrow(() -> new AppException(AppException.ErrorCode.RESOURCE_NOT_FOUND, "Мир не найден"));
        if (!"ACTIVE".equals(world.getStatusCode())) {
            throw new AppException(AppException.ErrorCode.CONFLICT, "Мир находится на техническом обслуживании");
        }
        if (sessionRepository.findActiveByUserId(currentUser.id()).isPresent()) {
            throw new AppException(AppException.ErrorCode.CONFLICT, "У игрока уже есть активная сессия");
        }
        long online = sessionRepository.countByWorldIdAndStatusCode(world.getId(), "ACTIVE");
        if (online >= world.getCapacity()) {
            throw new AppException(AppException.ErrorCode.CONFLICT, "Мир заполнен, свободных слотов нет");
        }
        GameSession s = new GameSession();
        s.setId(UUID.randomUUID());
        s.setUserId(currentUser.id());
        s.setCharacterId(character.getId());
        s.setWorldId(world.getId());
        s.setStartedAt(OffsetDateTime.now());
        s.setStatusCode("ACTIVE");
        s.setCreatedAt(OffsetDateTime.now());
        s.setUpdatedAt(OffsetDateTime.now());
        sessionRepository.save(s);
        return toDto(s);
    }

    @Transactional
    public FinishSessionResult finishSession(UUID sessionId, CurrentUser currentUser) {
        GameSession s = sessionRepository.findByIdAndUserId(sessionId, currentUser.id())
                .orElseThrow(() -> new AppException(AppException.ErrorCode.RESOURCE_NOT_FOUND, "Активная сессия не найдена"));
        if (!"ACTIVE".equals(s.getStatusCode())) {
            throw new AppException(AppException.ErrorCode.CONFLICT, "Сессия уже завершена");
        }
        GameWorld world = worldRepository.findById(s.getWorldId())
                .orElseThrow(() -> new AppException(AppException.ErrorCode.RESOURCE_NOT_FOUND, "Мир не найден"));
        OffsetDateTime endedAt = OffsetDateTime.now();
        long seconds = Duration.between(s.getStartedAt(), endedAt).getSeconds();
        int durationMinutes = (int) Math.floor(seconds / 60.0);
        int earnedExp = roundExp(durationMinutes, world.getExpMultiplier());

        s.setEndedAt(endedAt);
        s.setDurationMinutes(durationMinutes);
        s.setEarnedExp(earnedExp);
        s.setStatusCode("FINISHED");
        s.setUpdatedAt(OffsetDateTime.now());
        sessionRepository.save(s);

        GameCharacter character = characterRepository.findById(s.getCharacterId())
                .orElseThrow(() -> new AppException(AppException.ErrorCode.RESOURCE_NOT_FOUND, "Персонаж не найден"));
        int newExperience = character.getExperience() + earnedExp;
        int newLevel = 1 + (newExperience / 1000);
        character.setExperience(newExperience);
        character.setLevel(newLevel);
        character.setUpdatedAt(OffsetDateTime.now());
        characterRepository.save(character);

        return new FinishSessionResult(durationMinutes, earnedExp, newLevel);
    }

    @Transactional
    public SessionDTO patchSession(UUID id, PatchSessionRequest req, CurrentUser currentUser) {
        if (!currentUser.isModerator() && !currentUser.isAdmin()) {
            throw new AppException(AppException.ErrorCode.FORBIDDEN);
        }
        GameSession s = sessionRepository.findById(id)
                .orElseThrow(() -> new AppException(AppException.ErrorCode.RESOURCE_NOT_FOUND));
        boolean finishing = false;
        if (req.statusCode() != null) {
            String code = req.statusCode();
            if (!"ACTIVE".equals(code) && !"FINISHED".equals(code) && !"INTERRUPTED".equals(code)) {
                throw new AppException(AppException.ErrorCode.VALIDATION_ERROR, "Недопустимый статус сессии");
            }
            s.setStatusCode(code);
            if (!"ACTIVE".equals(code)) {
                finishing = true;
            }
        }
        if (req.earnedExp() != null) {
            if (req.earnedExp() < 0) {
                throw new AppException(AppException.ErrorCode.VALIDATION_ERROR, "earnedExp должен быть >= 0");
            }
            s.setEarnedExp(req.earnedExp());
        }
        if (finishing) {
            s.setEndedAt(OffsetDateTime.now());
            long seconds = Duration.between(s.getStartedAt(), s.getEndedAt()).getSeconds();
            s.setDurationMinutes((int) Math.floor(seconds / 60.0));
        }
        s.setUpdatedAt(OffsetDateTime.now());
        sessionRepository.save(s);
        return toDto(s);
    }

    @Transactional
    public void deleteSession(UUID id, CurrentUser currentUser) {
        if (!currentUser.isAdmin()) {
            throw new AppException(AppException.ErrorCode.FORBIDDEN);
        }
        GameSession s = sessionRepository.findById(id)
                .orElseThrow(() -> new AppException(AppException.ErrorCode.RESOURCE_NOT_FOUND));
        sessionRepository.delete(s);
    }

    private SessionDTO toDto(GameSession s) {
        return new SessionDTO(s.getId(), s.getUserId(), s.getCharacterId(), s.getWorldId(),
                s.getStartedAt(), s.getEndedAt(), s.getDurationMinutes(), s.getEarnedExp(),
                s.getStatusCode(), s.getCreatedAt(), s.getUpdatedAt());
    }

    private int roundExp(int minutes, BigDecimal multiplier) {
        return multiplier.multiply(new BigDecimal(minutes))
                .setScale(0, RoundingMode.HALF_UP).intValue();
    }
}
