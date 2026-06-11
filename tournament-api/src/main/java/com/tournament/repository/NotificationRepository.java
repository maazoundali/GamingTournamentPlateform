package com.tournament.repository;

import com.tournament.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByPlayerIdAndReadFalseOrderByCreatedAtDesc(Long playerId);

    @Modifying
    @Query("UPDATE Notification n SET n.read = true WHERE n.player.id = :playerId AND n.read = false")
    void markAllReadByPlayerId(Long playerId);
}
