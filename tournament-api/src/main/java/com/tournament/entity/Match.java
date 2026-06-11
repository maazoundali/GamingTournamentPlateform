package com.tournament.entity;

import com.tournament.enums.MatchStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "matches", indexes = {
    @Index(name = "idx_match_tournament", columnList = "tournament_id"),
    @Index(name = "idx_match_status",     columnList = "status"),
    @Index(name = "idx_match_round",      columnList = "tournament_id, round")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Match {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tournament_id", nullable = false)
    private Tournament tournament;

    // ── Teams (replaces player1/player2) ──────────────────
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team1_id", nullable = false)
    private Team team1;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team2_id", nullable = false)
    private Team team2;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "winner_team_id")
    private Team winnerTeam;

    // ── Match Details ─────────────────────────────────────
    @Column(nullable = false)
    private Integer round;

    private Integer scoreTeam1;
    private Integer scoreTeam2;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MatchStatus status = MatchStatus.SCHEDULED;

    private LocalDateTime scheduledAt;
    private LocalDateTime playedAt;

    // ── Helper ────────────────────────────────────────────
    public boolean isDraw() {
        return scoreTeam1 != null
            && scoreTeam2 != null
            && scoreTeam1.equals(scoreTeam2);
    }
}