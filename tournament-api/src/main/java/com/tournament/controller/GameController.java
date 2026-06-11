package com.tournament.controller;

import com.tournament.dto.request.GameRequest;
import com.tournament.dto.response.GameResponse;
import com.tournament.service.GameService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Games", description = "Browse and manage games")
@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/games")
@RequiredArgsConstructor
public class GameController {

    private final GameService gameService;

    // GET /api/games  — public
    @GetMapping
    public ResponseEntity<List<GameResponse>> getAllGames() {
        return ResponseEntity.ok(gameService.getAllGames());
    }

    // GET /api/games/{id}  — public
    @GetMapping("/{id}")
    public ResponseEntity<GameResponse> getGameById(@PathVariable Long id) {
        return ResponseEntity.ok(gameService.getGameById(id));
    }

    // GET /api/games/search?keyword=xxx  — public
    @GetMapping("/search")
    public ResponseEntity<List<GameResponse>> searchGames(
            @RequestParam String keyword) {
        return ResponseEntity.ok(gameService.searchGames(keyword));
    }

    // POST /api/games  — admin only
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<GameResponse> createGame(
            @Valid @RequestBody GameRequest request) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(gameService.createGame(request));
    }

    // PUT /api/games/{id}  — admin only
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<GameResponse> updateGame(
            @PathVariable Long id,
            @Valid @RequestBody GameRequest request) {
        return ResponseEntity.ok(gameService.updateGame(id, request));
    }

    // DELETE /api/games/{id}  — admin only
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteGame(@PathVariable Long id) {
        gameService.deleteGame(id);
        return ResponseEntity.noContent().build();
    }
}