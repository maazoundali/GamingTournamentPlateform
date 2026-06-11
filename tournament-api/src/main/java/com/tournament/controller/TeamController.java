package com.tournament.controller;

import com.tournament.dto.request.InviteRequest;
import com.tournament.dto.request.TeamRequest;
import com.tournament.dto.response.TeamResponse;
import com.tournament.security.JwtUtil;
import com.tournament.service.TeamService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Teams", description = "Create teams, manage members and handle invitations")
@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/teams")
@RequiredArgsConstructor
public class TeamController {

    private final TeamService teamService;
    private final JwtUtil jwtUtil;

    // POST /api/teams?tournamentId=1  — Player creates a team
    @PostMapping
    @PreAuthorize("hasRole('PLAYER')")
    public ResponseEntity<TeamResponse> createTeam(
            @RequestParam Long tournamentId,
            @Valid @RequestBody TeamRequest request,
            @RequestHeader("Authorization") String authHeader) {

        Long captainId = extractUserId(authHeader);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(teamService.createTeam(tournamentId, request, captainId));
    }

    // GET /api/teams/{id}
    @GetMapping("/{id}")
    public ResponseEntity<TeamResponse> getTeamById(@PathVariable Long id) {
        return ResponseEntity.ok(teamService.getTeamById(id));
    }

    // GET /api/teams/my-teams
    @GetMapping("/my-teams")
    @PreAuthorize("hasRole('PLAYER')")
    public ResponseEntity<List<TeamResponse>> getMyTeams(
            @RequestHeader("Authorization") String authHeader) {

        Long playerId = extractUserId(authHeader);
        return ResponseEntity.ok(teamService.getPlayerTeams(playerId));
    }
    
    // POST /api/teams/{id}/invite  — Captain invites player
    @PostMapping("/{id}/invite")
    @PreAuthorize("hasRole('PLAYER')")
    public ResponseEntity<TeamResponse> invitePlayer(
            @PathVariable Long id,
            @Valid @RequestBody InviteRequest request,
            @RequestHeader("Authorization") String authHeader) {

        Long captainId = extractUserId(authHeader);
        return ResponseEntity.ok(teamService.invitePlayer(id, request, captainId));
    }

    // POST /api/teams/{id}/accept  — Player accepts invitation
    @PostMapping("/{id}/accept")
    @PreAuthorize("hasRole('PLAYER')")
    public ResponseEntity<TeamResponse> acceptInvitation(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authHeader) {

        Long playerId = extractUserId(authHeader);
        return ResponseEntity.ok(teamService.acceptInvitation(id, playerId));
    }

    // POST /api/teams/{id}/decline  — Player declines invitation
    @PostMapping("/{id}/decline")
    @PreAuthorize("hasRole('PLAYER')")
    public ResponseEntity<Void> declineInvitation(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authHeader) {

        Long playerId = extractUserId(authHeader);
        teamService.declineInvitation(id, playerId);
        return ResponseEntity.noContent().build();
    }

    // DELETE /api/teams/{id}/leave  — Player leaves team
    @DeleteMapping("/{id}/leave")
    @PreAuthorize("hasRole('PLAYER')")
    public ResponseEntity<Void> leaveTeam(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authHeader) {

        Long playerId = extractUserId(authHeader);
        teamService.leaveTeam(id, playerId);
        return ResponseEntity.noContent().build();
    }

    // DELETE /api/teams/{id}  — Captain or Admin disbands team
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> disbandTeam(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authHeader) {

        Long requesterId = extractUserId(authHeader);
        String role = jwtUtil.extractRole(jwtUtil.extractToken(authHeader));
        boolean isAdmin = "ADMIN".equals(role);
        teamService.disbandTeam(id, requesterId, isAdmin);
        return ResponseEntity.noContent().build();
    }

    // DELETE /api/teams/{teamId}/members/{playerId}  — kick
@DeleteMapping("/{teamId}/members/{playerId}")
@PreAuthorize("hasRole('PLAYER')")
public ResponseEntity<TeamResponse> kickMember(
        @PathVariable Long teamId,
        @PathVariable Long playerId,
        @RequestHeader("Authorization") String authHeader) {

    Long captainId = extractUserId(authHeader);
    return ResponseEntity.ok(
        teamService.kickMember(teamId, playerId, captainId));
}

// PATCH /api/teams/{teamId}/members/{playerId}/substitute
@PatchMapping("/{teamId}/members/{playerId}/substitute")
@PreAuthorize("hasRole('PLAYER')")
public ResponseEntity<TeamResponse> setSubstitute(
        @PathVariable Long teamId,
        @PathVariable Long playerId,
        @RequestHeader("Authorization") String authHeader) {

    Long captainId = extractUserId(authHeader);
    return ResponseEntity.ok(
        teamService.setSubstitute(teamId, playerId, captainId));
}

// PATCH /api/teams/{teamId}/members/{playerId}/promote
@PatchMapping("/{teamId}/members/{playerId}/promote")
@PreAuthorize("hasRole('PLAYER')")
public ResponseEntity<TeamResponse> promoteMember(
        @PathVariable Long teamId,
        @PathVariable Long playerId,
        @RequestHeader("Authorization") String authHeader) {

    Long captainId = extractUserId(authHeader);
    return ResponseEntity.ok(
        teamService.promoteMember(teamId, playerId, captainId));
}
    // GET /api/teams/my-invitations  — Player's pending invitations
    @GetMapping("/my-invitations")
    @PreAuthorize("hasRole('PLAYER')")
    public ResponseEntity<List<TeamResponse>> getMyInvitations(
            @RequestHeader("Authorization") String authHeader) {

        Long playerId = extractUserId(authHeader);
        return ResponseEntity.ok(teamService.getPlayerInvitations(playerId));
    }

    // ── Helper ─────────────────────────────────────────────
    private Long extractUserId(String authHeader) {
        return jwtUtil.extractUserId(jwtUtil.extractToken(authHeader));
    }
}