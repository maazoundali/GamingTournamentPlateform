package com.tournament.service;

import com.tournament.entity.RefreshToken;
import com.tournament.entity.User;
import com.tournament.exception.BusinessException;
import com.tournament.repository.RefreshTokenRepository;
import com.tournament.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    @Value("${app.jwt.refresh-expiration}")
    private Long refreshExpirationSeconds;

    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository         userRepository;

    // ── Create or replace refresh token for user ───────

    @Transactional
    public RefreshToken createRefreshToken(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("User not found"));

        // Delete any existing token via JPQL — executes immediately,
        // preventing the flush-order issue (INSERT before DELETE) that
        // triggers the unique constraint on user_id.
        refreshTokenRepository.deleteByUserId(userId);

        RefreshToken token = RefreshToken.builder()
                .user(user)
                .token(UUID.randomUUID().toString())
                .expiryDate(
                    Instant.now().plusSeconds(refreshExpirationSeconds)
                )
                .build();

        return refreshTokenRepository.save(token);
    }

    // ── Validate and return token ──────────────────────

    @Transactional
    public RefreshToken validateRefreshToken(String token) {
        RefreshToken refreshToken = refreshTokenRepository
                .findByToken(token)
                .orElseThrow(() ->
                    new BusinessException("Refresh token not found. Please login again."));

        if (refreshToken.isExpired()) {
            refreshTokenRepository.delete(refreshToken);
            throw new BusinessException("Refresh token expired. Please login again.");
        }

        return refreshToken;
    }

    // ── Revoke token on logout ─────────────────────────

    @Transactional
    public void revokeByUserId(Long userId) {
        refreshTokenRepository.deleteByUserId(userId);
    }
}