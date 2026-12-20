package ru.student.variant30.playverse.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.student.variant30.playverse.entity.SessionStatus;

public interface SessionStatusRepository extends JpaRepository<SessionStatus, String> {
}
