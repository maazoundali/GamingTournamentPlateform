package com.tournament.controller;

import com.tournament.dto.request.ChangeEmailRequest;
import com.tournament.dto.request.ChangePasswordRequest;
import com.tournament.dto.request.ResetPlayerPasswordRequest;
import com.tournament.security.JwtUtil;
import com.tournament.service.AccountService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "Account", description = "Change password and email for the authenticated user")
@RestController
@RequestMapping("/api/account")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;
    private final JwtUtil        jwtUtil;

    // ── Change own password ────────────────────────────
    // Both ADMIN and PLAYER can use this

    @PutMapping("/password")
    public ResponseEntity<Map<String, String>> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            @RequestHeader("Authorization") String authHeader) {

        Long userId = extractUserId(authHeader);
        accountService.changePassword(userId, request);
        return ResponseEntity.ok(
            Map.of("message", "Password changed successfully."));
    }

    // ── Change own email ───────────────────────────────

    @PutMapping("/email")
    public ResponseEntity<Map<String, String>> changeEmail(
            @Valid @RequestBody ChangeEmailRequest request,
            @RequestHeader("Authorization") String authHeader) {

        Long userId = extractUserId(authHeader);
        accountService.changeEmail(userId, request);
        return ResponseEntity.ok(
            Map.of("message", "Email changed successfully."));
    }

    // ── Admin resets a player password ─────────────────

    @PutMapping("/players/{playerId}/reset-password")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> resetPlayerPassword(
            @PathVariable Long playerId,
            @Valid @RequestBody ResetPlayerPasswordRequest request) {

        accountService.resetPlayerPassword(playerId, request);
        return ResponseEntity.ok(
            Map.of("message", "Player password reset successfully."));
    }

    // ── Helper ─────────────────────────────────────────

    private Long extractUserId(String authHeader) {
        return jwtUtil.extractUserId(jwtUtil.extractToken(authHeader));
    }
}