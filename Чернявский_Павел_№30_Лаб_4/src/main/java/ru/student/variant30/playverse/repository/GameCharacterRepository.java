package ru.student.variant30.playverse.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.student.variant30.playverse.entity.GameCharacter;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GameCharacterRepository extends JpaRepository<GameCharacter, UUID> {
    Optional<GameCharacter> findByNickname(String nickname);
    boolean existsByNickname(String nickname);
    List<GameCharacter> findByUserId(UUID userId);
    List<GameCharacter> findByWorldId(UUID worldId);
    List<GameCharacter> findByWorldIdAndStatusCode(UUID worldId, String statusCode);
    @Query("SELECT c FROM GameCharacter c WHERE c.id = :id AND c.userId = :userId")
    Optional<GameCharacter> findByIdAndUserId(@Param("id") UUID id, @Param("userId") UUID userId);
}
