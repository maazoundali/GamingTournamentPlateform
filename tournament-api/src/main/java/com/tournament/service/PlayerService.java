package com.tournament.service;

import com.tournament.dto.request.UpdateProfileRequest;
import com.tournament.dto.response.PlayerResponse;
import com.tournament.dto.response.PlayerSuggestionResponse;
import com.tournament.entity.Player;
import com.tournament.exception.BusinessException;
import com.tournament.exception.ResourceNotFoundException;
import com.tournament.repository.PlayerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.tournament.service.RefreshTokenService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PlayerService {

    private final PlayerRepository playerRepository;
    private final RefreshTokenService refreshTokenService;

    // ── Get All Players ────────────────────────────────────

    @Transactional(readOnly = true)
    public List<PlayerResponse> getAllPlayers() {
        return playerRepository.findAll()
                .stream()
                .map(PlayerResponse::from)
                .toList();
    }

    // ── Get One ────────────────────────────────────────────

    @Transactional(readOnly = true)
    public PlayerResponse getPlayerById(Long id) {
        return PlayerResponse.from(findById(id));
    }

    // ── Get by Username ────────────────────────────────────

    @Transactional(readOnly = true)
    public PlayerResponse getPlayerByUsername(String username) {
        Player player = playerRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Player not found: " + username));
        return PlayerResponse.from(player);
    }
    // ── Update Own Profile ─────────────────────────────────

    @Transactional
    public PlayerResponse updateMyProfile(Long playerId,
                                       UpdateProfileRequest request) {
            Player player = findById(playerId);

            // Check nickname conflict only if it changed
            if (!player.getNickname().equals(request.getNickname())
                && playerRepository.existsByNickname(request.getNickname())) {
            throw new BusinessException(
                "Nickname already taken: " + request.getNickname());
        }

        player.setNickname(request.getNickname());
        player.setCountry(request.getCountry());
        player.setGender(request.getGender());   // ← add
        player.setAge(request.getAge());  
        player.setAvatarUrl(request.getAvatarUrl());

        return PlayerResponse.from(playerRepository.save(player));
    }

    // ── Global Leaderboard ─────────────────────────────────

    @Transactional(readOnly = true)
    public List<PlayerResponse> getGlobalLeaderboard() {
        return playerRepository.findAllOrderByGlobalScoreDesc()
                .stream()
                .map(PlayerResponse::from)
                .toList();
    }

    // ── Delete Player (Admin) ──────────────────────────────

    @Transactional
    public void deletePlayer(Long id) {
        Player player = findById(id);

        // 1. Revoke refresh token first (removes from refresh_tokens table)
        refreshTokenService.revokeByUserId(id);

        // 2. Now safe to delete the player
        playerRepository.delete(player);
    }

    // ── Username Autocomplete ──────────────────────────────

    @Transactional(readOnly = true)
    public List<PlayerSuggestionResponse> searchByUsername(String q) {
        if (q == null || q.isBlank()) return List.of();
        return playerRepository.findTop10ByUsernameContainingIgnoreCase(q)
                .stream()
                .map(PlayerSuggestionResponse::from)
                .toList();
    }

    // ── Internal Helper ────────────────────────────────────

    public Player findById(Long id) {
        return playerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Player", id));
    }
}