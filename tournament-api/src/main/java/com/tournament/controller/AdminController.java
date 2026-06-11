package com.tournament.controller;

import com.tournament.repository.MatchRepository;
import com.tournament.repository.PlayerRepository;
import com.tournament.repository.TournamentRepository;
import com.tournament.enums.MatchStatus;
import com.tournament.enums.TournamentStatus;
import com.tournament.service.RankingService;
import com.tournament.dto.response.PlayerRankingResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "Admin", description = "Admin-only statistics and management endpoints")
@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")      // All routes in this controller require ADMIN
public class AdminController {

    private final PlayerRepository playerRepository;
    private final TournamentRepository tournamentRepository;
    private final MatchRepository matchRepository;
    private final RankingService rankingService;

    // GET /api/admin/stats
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        Map<String, Object> stats = new HashMap<>();

        stats.put("totalPlayers",
                playerRepository.count());

        stats.put("totalTournaments",
                tournamentRepository.count());

        stats.put("activeTournaments",
                tournamentRepository.countActiveTournaments());

        stats.put("completedTournaments",
                tournamentRepository.findByStatus(TournamentStatus.COMPLETED).size());

        stats.put("upcomingTournaments",
                tournamentRepository.findByStatus(TournamentStatus.UPCOMING).size());

        stats.put("totalMatchesPlayed",
                matchRepository.countByStatus(MatchStatus.COMPLETED));

        stats.put("scheduledMatches",
                matchRepository.countByStatus(MatchStatus.SCHEDULED));

        return ResponseEntity.ok(stats);
    }

    // GET /api/admin/leaderboard
    @GetMapping("/leaderboard")
       public ResponseEntity<List<PlayerRankingResponse>> getGlobalLeaderboard() {
       return ResponseEntity.ok(rankingService.getGlobalLeaderboard());
     }
}