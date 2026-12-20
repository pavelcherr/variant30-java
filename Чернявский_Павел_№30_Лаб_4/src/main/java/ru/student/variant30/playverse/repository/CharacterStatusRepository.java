package ru.student.variant30.playverse.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.student.variant30.playverse.entity.CharacterStatus;

public interface CharacterStatusRepository extends JpaRepository<CharacterStatus, String> {
}
