package com.tournament.entity;

import com.tournament.enums.InvitationStatus;
import com.tournament.enums.TeamStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "teams", indexes = {
    @Index(name = "idx_team_tournament", columnList = "tournament_id"),
    @Index(name = "idx_team_captain",    columnList = "captain_id"),
    @Index(name = "idx_team_status",     columnList = "status")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Team {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 10)
    private String tag;        // e.g. "TSM", "C9", "FNC"

    private String logoUrl;

    // ── Relationships ──────────────────────────────────────
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tournament_id", nullable = false)
    private Tournament tournament;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "captain_id", nullable = false)
    private Player captain;

    @Builder.Default
    @OneToMany(mappedBy = "team",
               cascade = CascadeType.ALL,
               orphanRemoval = true,
               fetch = FetchType.LAZY)
    private List<TeamMember> members = new ArrayList<>();

    // ── Status ────────────────────────────────────────────
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TeamStatus status = TeamStatus.FORMING;

    @CreationTimestamp
    private LocalDateTime createdAt;

    // ── Helpers ───────────────────────────────────────────

    // Count only accepted members
    public int getAcceptedMemberCount() {
        return (int) members.stream()
                .filter(m -> m.getInvitationStatus() == InvitationStatus.ACCEPTED)
                .count();
    }

    public boolean isFull(int requiredSize) {
        return getAcceptedMemberCount() >= requiredSize;
    }
}