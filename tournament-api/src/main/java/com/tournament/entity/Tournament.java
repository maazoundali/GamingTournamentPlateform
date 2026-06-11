package com.tournament.entity;

import com.tournament.enums.TournamentFormat;
import com.tournament.enums.TournamentStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "tournaments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Tournament {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 100)
    private String organizer; 

    @Column(columnDefinition = "TEXT")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "game_id", nullable = false)
    private Game game;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admin_id", nullable = false)
    private Admin admin;

    // ── Format Settings ───────────────────────────────────
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TournamentFormat format = TournamentFormat.SOLO;

    @Column(nullable = false)
    private Integer teamSize = 1;     // 1=solo, 2=duo, 3=trio, 5=squad

    @Column(nullable = false)
    private Integer maxTeams;         // max number of teams allowed

    // ── Status ────────────────────────────────────────────
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TournamentStatus status = TournamentStatus.UPCOMING;

    private LocalDate startDate;
    private LocalDate endDate;

    // ── Collections ───────────────────────────────────────
    @Builder.Default
    @OneToMany(mappedBy = "tournament",
               cascade = CascadeType.ALL,
               orphanRemoval = true,
               fetch = FetchType.LAZY)
    private List<Team> teams = new ArrayList<>();

    @Builder.Default
    @OneToMany(mappedBy = "tournament",
               cascade = CascadeType.ALL,
               orphanRemoval = true,
               fetch = FetchType.LAZY)
    private List<Participation> participations = new ArrayList<>();

    @Builder.Default
    @OneToMany(mappedBy = "tournament",
               cascade = CascadeType.ALL,
               orphanRemoval = true,
               fetch = FetchType.LAZY)
    private List<Match> matches = new ArrayList<>();

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    // ── Helpers ───────────────────────────────────────────
    public int getCurrentTeamCount() {
        return teams.size();
    }

    public boolean isFull() {
        return teams.size() >= maxTeams;
    }
}