package net.tayebi.notificationservice.repositories;

import net.tayebi.notificationservice.entities.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    boolean existsByEventId(String eventId);
    List<Notification> findByOwnerSubOrderByCreatedAtDesc(String ownerSub);
}
