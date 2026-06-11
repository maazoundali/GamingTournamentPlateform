package com.tournament.repository;

import com.tournament.entity.Participation;
import com.tournament.enums.ParticipationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ParticipationRepository extends JpaRepository<Participation, Long> {

    boolean existsByTeamIdAndTournamentId(Long teamId, Long tournamentId);

    Optional<Participation> findByTeamIdAndTournamentId(Long teamId, Long tournamentId);

    List<Participation> findByTournamentId(Long tournamentId);

    long countByTournamentId(Long tournamentId);

    List<Participation> findByTournamentIdAndStatus(
        Long tournamentId, ParticipationStatus status);

    // Tournament ranking — ordered by points then wins
    @Query("""
        SELECT p FROM Participation p
        WHERE p.tournament.id = :tournamentId
        ORDER BY p.points DESC, p.wins DESC
    """)
    List<Participation> findRankedByTournamentId(Long tournamentId);

    // ── Fixed: valid JPQL path navigation (no ON clause) ──
    @Query("""
        SELECT tm.player.id,
               tm.player.nickname,
               SUM(p.points),
               SUM(p.wins)
        FROM Participation p
        JOIN p.team t
        JOIN t.members tm
        WHERE tm.invitationStatus = 'ACCEPTED'
        GROUP BY tm.player.id, tm.player.nickname
        ORDER BY SUM(p.points) DESC
    """)
    List<Object[]> findGlobalLeaderboard();
}