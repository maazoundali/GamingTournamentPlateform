package com.tournament.controller;

import com.tournament.dto.request.MatchResultRequest;
import com.tournament.dto.response.MatchResponse;
import com.tournament.service.MatchService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Matches", description = "View matches and submit results")
@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/matches")
@RequiredArgsConstructor
public class MatchController {

    private final MatchService matchService;

    // GET /api/matches/{id}
    @GetMapping("/{id}")
    public ResponseEntity<MatchResponse> getMatchById(
            @PathVariable Long id) {
        return ResponseEntity.ok(matchService.getMatchById(id));
    }

    // GET /api/matches/player/{playerId}
    @GetMapping("/player/{playerId}")
    public ResponseEntity<List<MatchResponse>> getPlayerMatches(
            @PathVariable Long playerId) {
        return ResponseEntity.ok(matchService.getPlayerMatches(playerId));
    }

    // PUT /api/matches/{id}/result  — admin only
    @PutMapping("/{id}/result")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MatchResponse> submitResult(
            @PathVariable Long id,
            @Valid @RequestBody MatchResultRequest request) {
        return ResponseEntity.ok(matchService.submitResult(id, request));
    }
}