package com.tournament.repository;

import com.tournament.entity.TeamMember;
import com.tournament.enums.InvitationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TeamMemberRepository extends JpaRepository<TeamMember, Long> {

    Optional<TeamMember> findByTeamIdAndPlayerId(Long teamId, Long playerId);

    @Query("""
    SELECT tm FROM TeamMember tm
    JOIN FETCH tm.team t
    JOIN FETCH t.tournament
    JOIN FETCH t.captain
    LEFT JOIN FETCH t.members tm2
    LEFT JOIN FETCH tm2.player
    WHERE tm.player.id = :playerId
    AND tm.invitationStatus = 'ACCEPTED'
""")
List<TeamMember> findByPlayerIdWithTeamDetails(Long playerId);

    List<TeamMember> findByTeamId(Long teamId);

    // Check if player is already in ANY team for a tournament
    @Query("""
        SELECT COUNT(tm) > 0 FROM TeamMember tm
        WHERE tm.player.id = :playerId
        AND tm.team.tournament.id = :tournamentId
        AND tm.invitationStatus = 'ACCEPTED'
    """)
    boolean existsAcceptedMemberInTournament(Long playerId, Long tournamentId);

    // Get all pending invitations for a player
    @Query("""
        SELECT tm FROM TeamMember tm
        WHERE tm.player.id = :playerId
        AND tm.invitationStatus = 'PENDING'
    """)
    List<TeamMember> findPendingInvitationsByPlayerId(Long playerId);

    // Count accepted members in a team
    long countByTeamIdAndInvitationStatus(Long teamId, InvitationStatus status);
}