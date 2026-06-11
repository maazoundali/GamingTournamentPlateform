package com.tournament.entity;

import com.tournament.enums.ParticipationStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(
    name = "participations",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_team_tournament",
        columnNames = {"team_id", "tournament_id"}
    )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Participation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ── Now Team-based (not Player-based) ─────────────────
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team_id", nullable = false)
    private Team team;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tournament_id", nullable = false)
    private Tournament tournament;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ParticipationStatus status = ParticipationStatus.REGISTERED;

    @Column(columnDefinition = "INT DEFAULT 0")
    private Integer points = 0;

    @Column(columnDefinition = "INT DEFAULT 0")
    private Integer wins = 0;

    @Column(columnDefinition = "INT DEFAULT 0")
    private Integer losses = 0;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime registeredAt;

    // ── Helpers ───────────────────────────────────────────
    public void addWin()  { this.wins++;   this.points += 3; }
    public void addLoss() { this.losses++; }
    public void addDraw() { this.points += 1; }
}