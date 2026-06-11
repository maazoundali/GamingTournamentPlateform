package com.tournament.controller;

import com.tournament.dto.response.NotificationResponse;
import com.tournament.security.JwtUtil;
import com.tournament.service.NotificationService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Notifications", description = "In-app notifications for players")
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;
    private final JwtUtil             jwtUtil;

    // GET /api/notifications — unread notifications for the current player
    @GetMapping
    @PreAuthorize("hasRole('PLAYER')")
    public ResponseEntity<List<NotificationResponse>> getUnread(
            @RequestHeader("Authorization") String authHeader) {
        Long playerId = jwtUtil.extractUserId(jwtUtil.extractToken(authHeader));
        return ResponseEntity.ok(notificationService.getUnread(playerId));
    }

    // PATCH /api/notifications/read-all — mark all as read
    @PatchMapping("/read-all")
    @PreAuthorize("hasRole('PLAYER')")
    public ResponseEntity<Void> markAllRead(
            @RequestHeader("Authorization") String authHeader) {
        Long playerId = jwtUtil.extractUserId(jwtUtil.extractToken(authHeader));
        notificationService.markAllRead(playerId);
        return ResponseEntity.noContent().build();
    }
}
