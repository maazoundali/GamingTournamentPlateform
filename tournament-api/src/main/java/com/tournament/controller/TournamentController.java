package com.tournament.controller;

import com.tournament.dto.request.TournamentRequest;
import com.tournament.dto.response.MatchResponse;
import com.tournament.dto.response.RankingResponse;
import com.tournament.dto.response.TeamResponse;
import com.tournament.dto.response.TournamentResponse;
import com.tournament.enums.TournamentStatus;
import com.tournament.security.JwtUtil;
import com.tournament.service.MatchService;
import com.tournament.service.RankingService;
import com.tournament.service.TeamService;
import com.tournament.service.TournamentService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Tournaments", description = "Create, manage and browse tournaments")
@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/tournaments")
@RequiredArgsConstructor
public class TournamentController {

    private final TournamentService tournamentService;
    private final MatchService matchService;
    private final RankingService rankingService;
    private final TeamService teamService;
    private final JwtUtil jwtUtil;

    // ── Public ─────────────────────────────────────────────

    @GetMapping
    public ResponseEntity<List<TournamentResponse>> getAllTournaments() {
        return ResponseEntity.ok(tournamentService.getAllTournaments());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TournamentResponse> getTournamentById(
            @PathVariable Long id) {
        return ResponseEntity.ok(tournamentService.getTournamentById(id));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<TournamentResponse>> getByStatus(
            @PathVariable TournamentStatus status) {
        return ResponseEntity.ok(
            tournamentService.getTournamentsByStatus(status));
    }

    @GetMapping("/{id}/rankings")
    public ResponseEntity<List<RankingResponse>> getRankings(
            @PathVariable Long id) {
        return ResponseEntity.ok(rankingService.getTournamentRanking(id));
    }

    @GetMapping("/{id}/matches")
    public ResponseEntity<List<MatchResponse>> getTournamentMatches(
            @PathVariable Long id) {
        return ResponseEntity.ok(matchService.getTournamentMatches(id));
    }

    @GetMapping("/{id}/matches/round/{round}")
    public ResponseEntity<List<MatchResponse>> getMatchesByRound(
            @PathVariable Long id,
            @PathVariable Integer round) {
        return ResponseEntity.ok(matchService.getMatchesByRound(id, round));
    }

    @GetMapping("/{id}/teams")
    public ResponseEntity<List<TeamResponse>> getTournamentTeams(
            @PathVariable Long id) {
        return ResponseEntity.ok(teamService.getTournamentTeams(id));
    }

    @GetMapping("/{id}/teams/ready")
    public ResponseEntity<List<TeamResponse>> getReadyTeams(
            @PathVariable Long id) {
        return ResponseEntity.ok(teamService.getReadyTeams(id));
    }

    // ── Admin ──────────────────────────────────────────────

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TournamentResponse> createTournament(
            @Valid @RequestBody TournamentRequest request,
            @RequestHeader("Authorization") String authHeader) {

        Long adminId = extractUserId(authHeader);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(tournamentService.createTournament(request, adminId));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TournamentResponse> updateTournament(
            @PathVariable Long id,
            @Valid @RequestBody TournamentRequest request) {
        return ResponseEntity.ok(
            tournamentService.updateTournament(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteTournament(@PathVariable Long id) {
        tournamentService.deleteTournament(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TournamentResponse> updateStatus(
            @PathVariable Long id,
            @RequestParam TournamentStatus status) {
        return ResponseEntity.ok(
            tournamentService.updateStatus(id, status));
    }

    @PostMapping("/{id}/generate-matches")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<MatchResponse>> generateMatches(
            @PathVariable Long id) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(matchService.generateFirstRound(id));
    }

    @PostMapping("/{id}/next-round")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<MatchResponse>> generateNextRound(
            @PathVariable Long id) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(matchService.generateNextRound(id));
    }
    // ── Helper ─────────────────────────────────────────────

    private Long extractUserId(String authHeader) {
        return jwtUtil.extractUserId(jwtUtil.extractToken(authHeader));
    }
}