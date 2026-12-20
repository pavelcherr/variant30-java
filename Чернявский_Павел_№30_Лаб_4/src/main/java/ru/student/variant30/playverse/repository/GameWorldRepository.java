package ru.student.variant30.playverse.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.student.variant30.playverse.entity.GameWorld;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GameWorldRepository extends JpaRepository<GameWorld, UUID> {
    Optional<GameWorld> findByName(String name);
    boolean existsByName(String name);
    List<GameWorld> findByStatusCode(String statusCode);
    @Query("SELECT w FROM GameWorld w WHERE w.id = :id")
    Optional<GameWorld> findByIdFetch(@Param("id") UUID id);
}
