package com.tournament.dto.response;

import com.tournament.entity.Notification;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class NotificationResponse {
    private Long          id;
    private String        message;
    private Long          teamId;
    private boolean       read;
    private LocalDateTime createdAt;

    public static NotificationResponse from(Notification n) {
        NotificationResponse dto = new NotificationResponse();
        dto.id        = n.getId();
        dto.message   = n.getMessage();
        dto.teamId    = n.getTeamId();
        dto.read      = n.isRead();
        dto.createdAt = n.getCreatedAt();
        return dto;
    }
}
