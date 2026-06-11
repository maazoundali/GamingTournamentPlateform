package com.tournament.repository;

import com.tournament.entity.Team;
import com.tournament.enums.TeamStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TeamRepository extends JpaRepository<Team, Long> {

    List<Team> findByTournamentId(Long tournamentId);

    List<Team> findByTournamentIdAndStatus(Long tournamentId, TeamStatus status);

    boolean existsByNameAndTournamentId(String name, Long tournamentId);

    // All teams a player is captain of in a tournament
    @Query("""
        SELECT t FROM Team t
        WHERE t.captain.id = :playerId
        AND t.tournament.id = :tournamentId
    """)
    List<Team> findByCaptainIdAndTournamentId(Long playerId, Long tournamentId);

    // Count ready teams in a tournament
    long countByTournamentIdAndStatus(Long tournamentId, TeamStatus status);
}