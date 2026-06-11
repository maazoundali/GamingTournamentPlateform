package com.tournament.repository;

import com.tournament.entity.Match;
import com.tournament.enums.MatchStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MatchRepository extends JpaRepository<Match, Long> {

    List<Match> findByTournamentId(Long tournamentId);

    List<Match> findByTournamentIdAndRound(Long tournamentId, Integer round);

    List<Match> findByTournamentIdAndStatus(Long tournamentId, MatchStatus status);

    // Matches involving a specific team
    @Query("""
        SELECT m FROM Match m
        WHERE m.team1.id = :teamId OR m.team2.id = :teamId
    """)
    List<Match> findByTeamId(Long teamId);

    // Matches for a player (through team membership)
    @Query("""
        SELECT m FROM Match m
        WHERE m.team1.id IN (
            SELECT tm.team.id FROM TeamMember tm
            WHERE tm.player.id = :playerId
            AND tm.invitationStatus = 'ACCEPTED'
        )
        OR m.team2.id IN (
            SELECT tm.team.id FROM TeamMember tm
            WHERE tm.player.id = :playerId
            AND tm.invitationStatus = 'ACCEPTED'
        )
    """)
    List<Match> findByPlayerId(Long playerId);

    @Query("""
        SELECT MAX(m.round) FROM Match m
        WHERE m.tournament.id = :tournamentId
    """)
    Integer findMaxRoundByTournamentId(Long tournamentId);

    @Query("""
        SELECT COUNT(m) FROM Match m
        WHERE m.tournament.id = :tournamentId
        AND m.round = :round
        AND m.status <> 'COMPLETED'
    """)
    long countUncompletedMatchesInRound(Long tournamentId, Integer round);

    long countByStatus(MatchStatus status);
}