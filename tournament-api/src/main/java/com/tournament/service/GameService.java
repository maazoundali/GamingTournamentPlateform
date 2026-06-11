package com.tournament.service;

import com.tournament.dto.request.GameRequest;
import com.tournament.dto.response.GameResponse;
import com.tournament.entity.Game;
import com.tournament.exception.BusinessException;
import com.tournament.exception.ResourceNotFoundException;
import com.tournament.repository.GameRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GameService {

    private final GameRepository gameRepository;

    // ── Get All ────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<GameResponse> getAllGames() {
        return gameRepository.findAll()
                .stream()
                .map(GameResponse::from)
                .toList();
    }

    // ── Get One ────────────────────────────────────────────

    @Transactional(readOnly = true)
    public GameResponse getGameById(Long id) {
        Game game = findById(id);
        return GameResponse.from(game);
    }

    // ── Search ─────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<GameResponse> searchGames(String keyword) {
        return gameRepository.searchByName(keyword)
                .stream()
                .map(GameResponse::from)
                .toList();
    }

    // ── Create ─────────────────────────────────────────────

    @Transactional
    public GameResponse createGame(GameRequest request) {
        if (gameRepository.existsByName(request.getName()))
            throw new BusinessException("Game already exists: " + request.getName());

        Game game = Game.builder()
                .name(request.getName())
                .genre(request.getGenre())
                .description(request.getDescription())
                .coverUrl(request.getCoverUrl())
                .build();

        return GameResponse.from(gameRepository.save(game));
    }

    // ── Update ─────────────────────────────────────────────

    @Transactional
    public GameResponse updateGame(Long id, GameRequest request) {
        Game game = findById(id);

        // Only check name conflict if name actually changed
        if (!game.getName().equals(request.getName())
                && gameRepository.existsByName(request.getName())) {
            throw new BusinessException("Game name already taken: " + request.getName());
        }

        game.setName(request.getName());
        game.setGenre(request.getGenre());
        game.setDescription(request.getDescription());
        game.setCoverUrl(request.getCoverUrl());

        return GameResponse.from(gameRepository.save(game));
    }

    // ── Delete ─────────────────────────────────────────────

    @Transactional
    public void deleteGame(Long id) {
        Game game = findById(id);

        if (!game.getTournaments().isEmpty())
            throw new BusinessException(
                "Cannot delete game with existing tournaments. " +
                "Delete or reassign tournaments first."
            );

        gameRepository.delete(game);
    }

    // ── Internal helper ────────────────────────────────────

    public Game findById(Long id) {
        return gameRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Game", id));
    }
}