package ru.student.variant30.playverse.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.student.variant30.playverse.entity.GameSession;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GameSessionRepository extends JpaRepository<GameSession, UUID> {
    List<GameSession> findByUserId(UUID userId);
    List<GameSession> findByWorldId(UUID worldId);
    @Query("SELECT s FROM GameSession s WHERE s.userId = :userId AND s.statusCode = 'ACTIVE'")
    Optional<GameSession> findActiveByUserId(@Param("userId") UUID userId);
    @Query("SELECT s FROM GameSession s WHERE s.characterId = :characterId AND s.statusCode = 'ACTIVE'")
    Optional<GameSession> findActiveByCharacterId(@Param("characterId") UUID characterId);
    Long countByWorldIdAndStatusCode(UUID worldId, String statusCode);
    @Query("SELECT s FROM GameSession s WHERE s.id = :id AND s.userId = :userId")
    Optional<GameSession> findByIdAndUserId(@Param("id") UUID id, @Param("userId") UUID userId);
}
