package com.tournament.repository;

import com.tournament.entity.Player;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PlayerRepository extends JpaRepository<Player, Long> {

    Optional<Player> findByUsername(String username);

    List<Player> findTop10ByUsernameContainingIgnoreCase(String q);

    Optional<Player> findByEmail(String email);

    Optional<Player> findByNickname(String nickname);

    boolean existsByNickname(String nickname);

    // Players ranked by global score (leaderboard)
    @Query("SELECT p FROM Player p ORDER BY p.globalScore DESC")
    List<Player> findAllOrderByGlobalScoreDesc();

    // Players NOT yet registered in a given tournament
    @Query("""
        SELECT p FROM Player p
        WHERE p.id NOT IN (
            SELECT tm.player.id
            FROM Participation pa
            JOIN pa.team t
            JOIN t.members tm
            WHERE pa.tournament.id = :tournamentId
        )
    """)
    List<Player> findPlayersNotInTournament(Long tournamentId);
}