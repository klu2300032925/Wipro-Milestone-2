package com.vehiclerental.service;

import com.vehiclerental.entity.Admin;
import com.vehiclerental.entity.Notification;
import com.vehiclerental.exception.ResourceNotFoundException;
import com.vehiclerental.exception.UnauthorizedException;
import com.vehiclerental.repository.AdminRepository;
import com.vehiclerental.repository.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRepository notifRepo;
    private final AdminRepository adminRepo;

    public NotificationService(NotificationRepository notifRepo, AdminRepository adminRepo) {
        this.notifRepo = notifRepo;
        this.adminRepo = adminRepo;
    }

    @Transactional
    public void notifyCustomer(Long customerId, String title, String message, String type, String refCode) {
        saveNotification("CUSTOMER", customerId, title, message, type, refCode);
    }

    @Transactional
    public void notifyAllAdmins(String title, String message, String type, String refCode) {
        for (Admin a : adminRepo.findAll()) {
            if (a.isActive()) {
                saveNotification("ADMIN", a.getId(), title, message, type, refCode);
            }
        }
    }

    private void saveNotification(String role, Long recipientId, String title, String message, String type, String refCode) {
        Notification n = new Notification();
        n.setRecipientRole(role);
        n.setRecipientId(recipientId);
        n.setTitle(title);
        n.setMessage(message);
        n.setNotificationType(type == null ? "GENERAL" : type);
        n.setReferenceCode(refCode);
        n.setRead(false);
        notifRepo.save(n);
        log.info("[NOTIFICATION -> {}:{}] {} | {}", role, recipientId, title, message);
    }

    public List<Map<String, Object>> getUserNotifications(String role, Long userId) {
        return notifRepo.findByRecipientRoleAndRecipientIdOrderByCreatedAtDesc(role, userId)
                .stream().map(this::toMap).collect(Collectors.toList());
    }

    public long getUnreadCount(String role, Long userId) {
        return notifRepo.countByRecipientRoleAndRecipientIdAndReadFalse(role, userId);
    }

    public List<Map<String, Object>> getAllRecentNotifications() {
        return notifRepo.findTop100ByOrderByCreatedAtDesc()
                .stream().map(this::toMap).collect(Collectors.toList());
    }

    @Transactional
    public void markAsRead(Long notifId, String role, Long userId) {
        Notification n = notifRepo.findById(notifId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found."));
        if (!n.getRecipientRole().equalsIgnoreCase(role) || !n.getRecipientId().equals(userId)) {
            throw new UnauthorizedException("You cannot modify another user's notification.");
        }
        n.setRead(true);
        notifRepo.save(n);
    }

    @Transactional
    public void markAllAsRead(String role, Long userId) {
        List<Notification> list = notifRepo.findByRecipientRoleAndRecipientIdOrderByCreatedAtDesc(role, userId);
        for (Notification n : list) {
            if (!n.isRead()) {
                n.setRead(true);
                notifRepo.save(n);
            }
        }
    }

    private Map<String, Object> toMap(Notification n) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", n.getId());
        m.put("recipientRole", n.getRecipientRole());
        m.put("recipientId", n.getRecipientId());
        m.put("title", n.getTitle());
        m.put("message", n.getMessage());
        m.put("notificationType", n.getNotificationType());
        m.put("referenceCode", n.getReferenceCode());
        m.put("read", n.isRead());
        m.put("createdAt", n.getCreatedAt());
        return m;
    }
}
