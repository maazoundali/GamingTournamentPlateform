package com.tournament.service;

import com.tournament.dto.response.NotificationResponse;
import com.tournament.entity.Notification;
import com.tournament.entity.Player;
import com.tournament.repository.NotificationRepository;
import com.tournament.repository.PlayerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final PlayerRepository       playerRepository;

    @Transactional
    public void create(Long playerId, String message, Long teamId) {
        Player player = playerRepository.getReferenceById(playerId);
        Notification n = Notification.builder()
                .player(player)
                .message(message)
                .teamId(teamId)
                .read(false)
                .build();
        notificationRepository.save(n);
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> getUnread(Long playerId) {
        return notificationRepository
                .findByPlayerIdAndReadFalseOrderByCreatedAtDesc(playerId)
                .stream()
                .map(NotificationResponse::from)
                .toList();
    }

    @Transactional
    public void markAllRead(Long playerId) {
        notificationRepository.markAllReadByPlayerId(playerId);
    }
}
