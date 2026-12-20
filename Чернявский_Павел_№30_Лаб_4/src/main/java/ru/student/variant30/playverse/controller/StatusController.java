package ru.student.variant30.playverse.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.student.variant30.playverse.dto.ApiContracts;
import ru.student.variant30.playverse.dto.ApiDtos.StatusItem;
import ru.student.variant30.playverse.entity.CharacterStatus;
import ru.student.variant30.playverse.entity.SessionStatus;
import ru.student.variant30.playverse.entity.WorldStatus;
import ru.student.variant30.playverse.repository.CharacterStatusRepository;
import ru.student.variant30.playverse.repository.SessionStatusRepository;
import ru.student.variant30.playverse.repository.WorldStatusRepository;
import ru.student.variant30.playverse.security.SecurityContextHolder;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/statuses")
public class StatusController {
    private final WorldStatusRepository worldStatusRepository;
    private final CharacterStatusRepository characterStatusRepository;
    private final SessionStatusRepository sessionStatusRepository;

    public StatusController(WorldStatusRepository worldStatusRepository,
                            CharacterStatusRepository characterStatusRepository,
                            SessionStatusRepository sessionStatusRepository) {
        this.worldStatusRepository = worldStatusRepository;
        this.characterStatusRepository = characterStatusRepository;
        this.sessionStatusRepository = sessionStatusRepository;
    }

    @GetMapping("/worlds")
    public ResponseEntity<ApiContracts.ApiResponse<?>> worlds() {
        List<StatusItem> list = worldStatusRepository.findAll().stream()
                .sorted(java.util.Comparator.comparingInt(WorldStatus::getSortOrder))
                .map(s -> new StatusItem(s.getCode(), s.getTitle(), s.getSortOrder()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(new ApiContracts.ApiResponse<>(list));
    }

    @GetMapping("/characters")
    public ResponseEntity<ApiContracts.ApiResponse<?>> characters() {
        SecurityContextHolder.requireRole("USER", "MODERATOR", "ADMIN");
        List<StatusItem> list = characterStatusRepository.findAll().stream()
                .sorted(java.util.Comparator.comparingInt(CharacterStatus::getSortOrder))
                .map(s -> new StatusItem(s.getCode(), s.getTitle(), s.getSortOrder()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(new ApiContracts.ApiResponse<>(list));
    }

    @GetMapping("/sessions")
    public ResponseEntity<ApiContracts.ApiResponse<?>> sessions() {
        SecurityContextHolder.requireRole("USER", "MODERATOR", "ADMIN");
        List<StatusItem> list = sessionStatusRepository.findAll().stream()
                .sorted(java.util.Comparator.comparingInt(SessionStatus::getSortOrder))
                .map(s -> new StatusItem(s.getCode(), s.getTitle(), s.getSortOrder()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(new ApiContracts.ApiResponse<>(list));
    }
}
