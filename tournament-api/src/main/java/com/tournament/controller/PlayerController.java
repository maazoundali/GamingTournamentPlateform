package com.tournament.controller;

import com.tournament.dto.response.PlayerRankingResponse;
import com.tournament.dto.response.PlayerResponse;
import com.tournament.dto.response.PlayerSuggestionResponse;
import com.tournament.dto.response.TeamResponse;
import com.tournament.dto.response.TournamentResponse;
import com.tournament.dto.request.UpdateProfileRequest;
import com.tournament.security.JwtUtil;
import com.tournament.service.PlayerService;
import com.tournament.service.TournamentService;
import com.tournament.service.TeamService;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import com.tournament.service.RankingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Players", description = "Player profiles, leaderboard and team membership")
@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/players")
@RequiredArgsConstructor
public class PlayerController {

    private final PlayerService playerService;
    private final TournamentService tournamentService;
    private final RankingService rankingService;
    private final JwtUtil jwtUtil;
    private final TeamService teamService;

    // GET /api/players  — admin only
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<PlayerResponse>> getAllPlayers() {
        return ResponseEntity.ok(playerService.getAllPlayers());
    }

    // GET /api/players/search?q=  — any authenticated user (captain invite autocomplete)
    @GetMapping("/search")
    public ResponseEntity<List<PlayerSuggestionResponse>> searchPlayers(
            @RequestParam String q) {
        return ResponseEntity.ok(playerService.searchByUsername(q));
    }

    // GET /api/players/leaderboard  — public
    @GetMapping("/leaderboard")                            // ✅ added
    public ResponseEntity<List<PlayerRankingResponse>> getLeaderboard() {
        return ResponseEntity.ok(rankingService.getGlobalLeaderboard());
    }

    // GET /api/players/me  — authenticated player
    @GetMapping("/me")
    public ResponseEntity<PlayerResponse> getMyProfile(
            @RequestHeader("Authorization") String authHeader) {
        Long playerId = extractUserIdFromHeader(authHeader);
        return ResponseEntity.ok(playerService.getPlayerById(playerId));
    }

    // GET /api/players/me/tournaments  — authenticated player
    @GetMapping("/me/tournaments")
    public ResponseEntity<List<TournamentResponse>> getMyTournaments(
            @RequestHeader("Authorization") String authHeader) {
        Long playerId = extractUserIdFromHeader(authHeader);
        return ResponseEntity.ok(tournamentService.getPlayerTournaments(playerId));
    }

    // GET /api/players/{id}  — authenticated
    @GetMapping("/{id}")
    public ResponseEntity<PlayerResponse> getPlayerById(
            @PathVariable Long id) {
        return ResponseEntity.ok(playerService.getPlayerById(id));
    }

    // GET /api/players/{id}/tournaments  — authenticated
    @GetMapping("/{id}/tournaments")
    public ResponseEntity<List<TournamentResponse>> getPlayerTournaments(
            @PathVariable Long id) {
        return ResponseEntity.ok(tournamentService.getPlayerTournaments(id));
    }
    // GET /api/teams/my-teams — all teams current player is in
    @GetMapping("/my-teams")
    @PreAuthorize("hasRole('PLAYER')")
    public ResponseEntity<List<TeamResponse>> getMyTeams(
            @RequestHeader("Authorization") String authHeader) {

        Long playerId = extractUserIdFromHeader(authHeader);
        return ResponseEntity.ok(teamService.getPlayerTeams(playerId));
    }
    // PUT /api/players/me — update own profile
    @PutMapping("/me")
    @PreAuthorize("hasRole('PLAYER')")
    public ResponseEntity<PlayerResponse> updateMyProfile(
        @Valid @RequestBody UpdateProfileRequest request,
            @RequestHeader("Authorization") String authHeader) {

        Long playerId = extractUserIdFromHeader(authHeader);
        return ResponseEntity.ok(playerService.updateMyProfile(playerId, request));
    }

    // DELETE /api/players/{id}  — admin only
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deletePlayer(@PathVariable Long id) {
        playerService.deletePlayer(id);
        return ResponseEntity.noContent().build();
    }

    // ── Helper ─────────────────────────────────────────────

    private Long extractUserIdFromHeader(String authHeader) {
        return jwtUtil.extractUserId(jwtUtil.extractToken(authHeader));
    }
}