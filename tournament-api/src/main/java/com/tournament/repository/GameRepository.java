package com.tournament.repository;

import com.tournament.entity.Game;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GameRepository extends JpaRepository<Game, Long> {

    Optional<Game> findByName(String name);

    boolean existsByName(String name);

    // Search games by name (case-insensitive)
    @Query("SELECT g FROM Game g WHERE LOWER(g.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Game> searchByName(String keyword);

    // Most popular games by tournament count
    @Query("""
        SELECT g FROM Game g
        LEFT JOIN g.tournaments t
        GROUP BY g.id
        ORDER BY COUNT(t) DESC
    """)
    List<Game> findMostPopular();
}