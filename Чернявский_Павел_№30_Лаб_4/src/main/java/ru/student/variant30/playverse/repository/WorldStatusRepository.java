package ru.student.variant30.playverse.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.student.variant30.playverse.entity.WorldStatus;

public interface WorldStatusRepository extends JpaRepository<WorldStatus, String> {
}
