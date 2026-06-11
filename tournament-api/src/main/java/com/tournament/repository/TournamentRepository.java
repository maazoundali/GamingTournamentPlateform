package com.tournament.repository;

import com.tournament.entity.Tournament;
import com.tournament.enums.TournamentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TournamentRepository extends JpaRepository<Tournament, Long> {

    // All tournaments for a specific game
    List<Tournament> findByGameId(Long gameId);

    // All tournaments by status
    List<Tournament> findByStatus(TournamentStatus status);

    // Tournaments created by a specific admin
    List<Tournament> findByAdminId(Long adminId);

    // Tournaments a player is registered in
    @Query("""
        SELECT DISTINCT t FROM Tournament t
       JOIN t.participations p
        JOIN p.team team
        JOIN team.members tm
        WHERE tm.player.id = :playerId
    """)
    List<Tournament> findTournamentsByPlayerId(Long playerId);

    // Count active tournaments (upcoming + ongoing)
    @Query("""
        SELECT COUNT(t) FROM Tournament t
        WHERE t.status = 'UPCOMING'
        OR t.status = 'ONGOING'
    """)
    long countActiveTournaments();

    // Check if a tournament name already exists
    boolean existsByName(String name);
}