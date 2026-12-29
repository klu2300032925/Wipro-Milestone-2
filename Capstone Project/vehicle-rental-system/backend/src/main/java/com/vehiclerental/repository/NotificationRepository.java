package com.vehiclerental.repository;

import com.vehiclerental.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByRecipientRoleAndRecipientIdOrderByCreatedAtDesc(String recipientRole, Long recipientId);
    long countByRecipientRoleAndRecipientIdAndReadFalse(String recipientRole, Long recipientId);
    List<Notification> findTop100ByOrderByCreatedAtDesc();
}
