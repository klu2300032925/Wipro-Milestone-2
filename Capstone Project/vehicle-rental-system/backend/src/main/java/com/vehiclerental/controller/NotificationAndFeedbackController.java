package com.vehiclerental.controller;

import com.vehiclerental.security.AppUserPrincipal;
import com.vehiclerental.security.CurrentUserService;
import com.vehiclerental.service.FeedbackService;
import com.vehiclerental.service.NotificationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class NotificationAndFeedbackController {

    private final NotificationService notificationService;
    private final FeedbackService feedbackService;
    private final CurrentUserService currentUser;

    public NotificationAndFeedbackController(NotificationService notificationService,
                                             FeedbackService feedbackService,
                                             CurrentUserService currentUser) {
        this.notificationService = notificationService;
        this.feedbackService = feedbackService;
        this.currentUser = currentUser;
    }

    // ==================== NOTIFICATIONS (AUTH USER) ====================
    @GetMapping("/notifications")
    public ResponseEntity<Map<String, Object>> myNotifications() {
        AppUserPrincipal u = currentUser.requireCurrentUser();
        List<Map<String, Object>> items = notificationService.getUserNotifications(u.getRole(), u.getId());
        long unread = notificationService.getUnreadCount(u.getRole(), u.getId());
        return ResponseEntity.ok(Map.of("unreadCount", unread, "notifications", items));
    }

    @PatchMapping("/notifications/{id}/read")
    public ResponseEntity<Map<String, String>> markRead(@PathVariable Long id) {
        AppUserPrincipal u = currentUser.requireCurrentUser();
        notificationService.markAsRead(id, u.getRole(), u.getId());
        return ResponseEntity.ok(Map.of("message", "Marked as read."));
    }

    @PostMapping("/notifications/read-all")
    public ResponseEntity<Map<String, String>> markAllRead() {
        AppUserPrincipal u = currentUser.requireCurrentUser();
        notificationService.markAllAsRead(u.getRole(), u.getId());
        return ResponseEntity.ok(Map.of("message", "All notifications marked as read."));
    }

    @GetMapping("/admin/notifications")
    public ResponseEntity<List<Map<String, Object>>> adminAllNotifications() {
        return ResponseEntity.ok(notificationService.getAllRecentNotifications());
    }

    // ==================== FEEDBACK & RATINGS ====================
    @GetMapping("/vehicles/{vehicleId}/reviews")
    public ResponseEntity<Map<String, Object>> vehicleReviews(@PathVariable Long vehicleId) {
        return ResponseEntity.ok(feedbackService.getVehicleReviews(vehicleId));
    }

    @PostMapping("/customer/feedback")
    public ResponseEntity<Map<String, Object>> submitFeedback(@RequestBody Map<String, Object> body) {
        Long customerId = currentUser.requireCustomerId();
        Long bookingId = Long.parseLong(String.valueOf(body.get("bookingId")));
        int rating = Integer.parseInt(String.valueOf(body.get("rating")));
        String comment = body.get("comment") == null ? null : String.valueOf(body.get("comment"));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(feedbackService.submitFeedback(customerId, bookingId, rating, comment));
    }

    @GetMapping("/customer/feedback")
    public ResponseEntity<List<Map<String, Object>>> myFeedback() {
        return ResponseEntity.ok(feedbackService.getCustomerFeedback(currentUser.requireCustomerId()));
    }

    @GetMapping("/admin/feedback")
    public ResponseEntity<List<Map<String, Object>>> adminAllFeedback() {
        return ResponseEntity.ok(feedbackService.getAllFeedback());
    }

    @DeleteMapping("/admin/feedback/{id}")
    public ResponseEntity<Map<String, String>> deleteFeedback(@PathVariable Long id) {
        feedbackService.deleteFeedback(id);
        return ResponseEntity.ok(Map.of("message", "Feedback deleted."));
    }
}
