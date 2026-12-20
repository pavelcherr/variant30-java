package ru.student.variant30.playverse.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.student.variant30.playverse.dto.ApiDtos.*;
import ru.student.variant30.playverse.entity.GameWorld;
import ru.student.variant30.playverse.exception.AppException;
import ru.student.variant30.playverse.repository.GameCharacterRepository;
import ru.student.variant30.playverse.repository.GameSessionRepository;
import ru.student.variant30.playverse.repository.GameWorldRepository;
import ru.student.variant30.playverse.security.CurrentUser;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class WorldService {
    private final GameWorldRepository worldRepository;
    private final GameSessionRepository sessionRepository;
    private final GameCharacterRepository characterRepository;

    public WorldService(GameWorldRepository worldRepository,
                        GameSessionRepository sessionRepository,
                        GameCharacterRepository characterRepository) {
        this.worldRepository = worldRepository;
        this.sessionRepository = sessionRepository;
        this.characterRepository = characterRepository;
    }

    public List<WorldDTO> listWorlds() {
        return worldRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    public Optional<WorldDTO> getWorld(UUID id) {
        return worldRepository.findById(id).map(this::toDto);
    }

    @Transactional
    public WorldDTO createWorld(CreateWorldRequest req, CurrentUser actor) {
        if (!actor.isAdmin()) {
            throw new AppException(AppException.ErrorCode.FORBIDDEN);
        }
        validateAccessType(req.accessType());
        validateStatusCodeWorld(req.statusCode());
        if (req.capacity() == null || req.capacity() <= 0) {
            throw new AppException(AppException.ErrorCode.VALIDATION_ERROR, "Вместимость должна быть больше 0");
        }
        if (req.expMultiplier() == null || req.expMultiplier().signum() <= 0) {
            throw new AppException(AppException.ErrorCode.VALIDATION_ERROR, "Коэффициент опыта должен быть больше 0");
        }
        String name = req.name().trim();
        if (name.isBlank() || worldRepository.existsByName(name)) {
            throw new AppException(AppException.ErrorCode.CONFLICT, "Мир с таким названием уже существует");
        }
        GameWorld w = new GameWorld();
        w.setId(UUID.randomUUID());
        w.setName(name);
        w.setRegion(req.region().trim());
        w.setCapacity(req.capacity());
        w.setAccessType(req.accessType());
        w.setExpMultiplier(req.expMultiplier());
        w.setStatusCode(req.statusCode());
        w.setCreatedAt(OffsetDateTime.now());
        w.setUpdatedAt(OffsetDateTime.now());
        worldRepository.save(w);
        return toDto(w);
    }

    @Transactional
    public WorldDTO patchWorld(UUID id, PatchWorldRequest req, CurrentUser actor) {
        if (!actor.isAdmin()) {
            throw new AppException(AppException.ErrorCode.FORBIDDEN);
        }
        GameWorld w = worldRepository.findById(id)
                .orElseThrow(() -> new AppException(AppException.ErrorCode.RESOURCE_NOT_FOUND));
        if (req.name() != null) {
            String name = req.name().trim();
            if (name.isBlank()) {
                throw new AppException(AppException.ErrorCode.VALIDATION_ERROR, "Название мира не может быть пустым");
            }
            worldRepository.findByName(name).ifPresent(existing -> {
                if (!existing.getId().equals(id)) {
                    throw new AppException(AppException.ErrorCode.CONFLICT, "Мир с таким названием уже существует");
                }
            });
            w.setName(name);
        }
        if (req.region() != null) w.setRegion(req.region().trim());
        if (req.capacity() != null) {
            if (req.capacity() <= 0) throw new AppException(AppException.ErrorCode.VALIDATION_ERROR, "Вместимость должна быть больше 0");
            w.setCapacity(req.capacity());
        }
        if (req.accessType() != null) {
            validateAccessType(req.accessType());
            w.setAccessType(req.accessType());
        }
        if (req.expMultiplier() != null) {
            if (req.expMultiplier().signum() <= 0) throw new AppException(AppException.ErrorCode.VALIDATION_ERROR, "Коэффициент опыта должен быть больше 0");
            w.setExpMultiplier(req.expMultiplier());
        }
        if (req.statusCode() != null) {
            validateStatusCodeWorld(req.statusCode());
            w.setStatusCode(req.statusCode());
        }
        w.setUpdatedAt(OffsetDateTime.now());
        worldRepository.save(w);
        return toDto(w);
    }

    @Transactional
    public WorldDTO patchWorldStatus(UUID id, PatchWorldStatusRequest req, CurrentUser actor) {
        if (!actor.isModerator() && !actor.isAdmin()) {
            throw new AppException(AppException.ErrorCode.FORBIDDEN);
        }
        validateStatusCodeWorld(req.statusCode());
        GameWorld w = worldRepository.findById(id)
                .orElseThrow(() -> new AppException(AppException.ErrorCode.RESOURCE_NOT_FOUND));
        w.setStatusCode(req.statusCode());
        w.setUpdatedAt(OffsetDateTime.now());
        worldRepository.save(w);
        return toDto(w);
    }

    @Transactional
    public void deleteWorld(UUID id, CurrentUser actor) {
        if (!actor.isAdmin()) {
            throw new AppException(AppException.ErrorCode.FORBIDDEN);
        }
        GameWorld w = worldRepository.findById(id)
                .orElseThrow(() -> new AppException(AppException.ErrorCode.RESOURCE_NOT_FOUND));
        boolean hasCharacters = characterRepository.findByWorldId(id).stream().findAny().isPresent();
        if (hasCharacters) {
            throw new AppException(AppException.ErrorCode.CONFLICT, "В мире есть персонажи, удаление невозможно");
        }
        worldRepository.delete(w);
    }

    private WorldDTO toDto(GameWorld w) {
        long online = sessionRepository.countByWorldIdAndStatusCode(w.getId(), "ACTIVE");
        return new WorldDTO(w.getId(), w.getName(), w.getRegion(), w.getCapacity(),
                w.getAccessType(), w.getExpMultiplier(), w.getStatusCode(),
                Math.toIntExact(online), w.getCreatedAt(), w.getUpdatedAt());
    }

    private void validateAccessType(String t) {
        if (!"FREE".equals(t) && !"PREMIUM".equals(t)) {
            throw new AppException(AppException.ErrorCode.VALIDATION_ERROR, "Тип доступа должен быть FREE или PREMIUM");
        }
    }

    private void validateStatusCodeWorld(String code) {
        if (!"ACTIVE".equals(code) && !"MAINTENANCE".equals(code)) {
            throw new AppException(AppException.ErrorCode.VALIDATION_ERROR, "Статус мира должен быть ACTIVE или MAINTENANCE");
        }
    }

    public Map<String, Object> empty() {
        return Map.of();
    }
}
