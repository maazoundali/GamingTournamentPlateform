package com.tournament.service;

import com.tournament.dto.request.ChangeEmailRequest;
import com.tournament.dto.request.ChangePasswordRequest;
import com.tournament.dto.request.ResetPlayerPasswordRequest;
import com.tournament.dto.response.PlayerResponse;
import com.tournament.entity.Player;
import com.tournament.entity.User;
import com.tournament.exception.BusinessException;
import com.tournament.exception.ResourceNotFoundException;
import com.tournament.repository.PlayerRepository;
import com.tournament.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final UserRepository   userRepository;
    private final PlayerRepository playerRepository;
    private final PasswordEncoder  passwordEncoder;

    // ── Change own password (Player or Admin) ──────────

    @Transactional
    public void changePassword(Long userId,
                                ChangePasswordRequest request) {

        User user = findUser(userId);

        // Validate current password
        if (!passwordEncoder.matches(
                request.getCurrentPassword(), user.getPassword())) {
            throw new BusinessException("Current password is incorrect.");
        }

        // Validate new vs confirm
        if (!request.getNewPassword()
                     .equals(request.getConfirmPassword())) {
            throw new BusinessException(
                "New password and confirmation do not match.");
        }

        // Prevent reusing the same password
        if (passwordEncoder.matches(
                request.getNewPassword(), user.getPassword())) {
            throw new BusinessException(
                "New password must be different from current password.");
        }

        user.setPassword(
            passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    // ── Change own email (Player or Admin) ────────────

    @Transactional
    public void changeEmail(Long userId,
                             ChangeEmailRequest request) {

        User user = findUser(userId);

        // Validate current password
        if (!passwordEncoder.matches(
                request.getCurrentPassword(), user.getPassword())) {
            throw new BusinessException("Current password is incorrect.");
        }

        // Check email not already taken
        if (userRepository.existsByEmail(request.getNewEmail())
                && !user.getEmail().equals(request.getNewEmail())) {
            throw new BusinessException(
                "Email already in use: " + request.getNewEmail());
        }

        user.setEmail(request.getNewEmail());
        userRepository.save(user);
    }

    // ── Admin resets a player's password ──────────────

    @Transactional
    public void resetPlayerPassword(Long playerId,
                                     ResetPlayerPasswordRequest request) {

        Player player = playerRepository.findById(playerId)
                .orElseThrow(() ->
                    new ResourceNotFoundException("Player", playerId));

        player.setPassword(
            passwordEncoder.encode(request.getNewPassword()));
        playerRepository.save(player);
    }

    // ── Helper ─────────────────────────────────────────

    private User findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() ->
                    new ResourceNotFoundException("User", id));
    }
}