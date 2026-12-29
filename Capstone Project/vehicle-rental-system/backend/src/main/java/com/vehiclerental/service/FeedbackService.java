package com.vehiclerental.service;

import com.vehiclerental.entity.Booking;
import com.vehiclerental.entity.Feedback;
import com.vehiclerental.entity.enums.BookingStatus;
import com.vehiclerental.exception.BadRequestException;
import com.vehiclerental.exception.ConflictException;
import com.vehiclerental.exception.ResourceNotFoundException;
import com.vehiclerental.exception.UnauthorizedException;
import com.vehiclerental.repository.BookingRepository;
import com.vehiclerental.repository.FeedbackRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class FeedbackService {

    private final FeedbackRepository feedbackRepo;
    private final BookingRepository bookingRepo;
    private final NotificationService notificationService;

    public FeedbackService(FeedbackRepository feedbackRepo,
                           BookingRepository bookingRepo,
                           NotificationService notificationService) {
        this.feedbackRepo = feedbackRepo;
        this.bookingRepo = bookingRepo;
        this.notificationService = notificationService;
    }

    @Transactional
    public Map<String, Object> submitFeedback(Long customerId, Long bookingId, int rating, String comment) {
        if (rating < 1 || rating > 5) {
            throw new BadRequestException("Rating must be between 1 and 5 stars.");
        }
        Booking b = bookingRepo.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found."));
        if (!b.getCustomer().getId().equals(customerId)) {
            throw new UnauthorizedException("You can only review your own bookings.");
        }
        if (b.getStatus() == BookingStatus.CANCELLED) {
            throw new BadRequestException("Cancelled bookings cannot be reviewed.");
        }
        if (feedbackRepo.existsByBookingId(bookingId)) {
            throw new ConflictException("You have already submitted feedback for this booking.");
        }

        Feedback f = new Feedback();
        f.setBooking(b);
        f.setCustomer(b.getCustomer());
        f.setVehicle(b.getVehicle());
        f.setRating(rating);
        f.setComment(comment == null || comment.isBlank() ? null : comment.trim());
        Feedback saved = feedbackRepo.save(f);

        notificationService.notifyAllAdmins(
                "New Customer Review (" + rating + "★)",
                b.getCustomer().getFullName() + " rated " + b.getVehicle().getName() + " " + rating + "/5 for " + b.getBookingCode(),
                "FEEDBACK",
                b.getBookingCode()
        );
        return toMap(saved);
    }

    public Map<String, Object> getVehicleReviews(Long vehicleId) {
        List<Map<String, Object>> reviews = feedbackRepo.findByVehicleIdOrderByCreatedAtDesc(vehicleId)
                .stream().map(this::toMap).collect(Collectors.toList());
        Double avg = feedbackRepo.averageRatingByVehicleId(vehicleId);
        double rounded = avg == null ? 0.0 : BigDecimal.valueOf(avg).setScale(1, RoundingMode.HALF_UP).doubleValue();
        long count = feedbackRepo.countByVehicleId(vehicleId);
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("vehicleId", vehicleId);
        res.put("averageRating", rounded);
        res.put("totalReviews", count);
        res.put("reviews", reviews);
        return res;
    }

    public List<Map<String, Object>> getCustomerFeedback(Long customerId) {
        return feedbackRepo.findByCustomerIdOrderByCreatedAtDesc(customerId)
                .stream().map(this::toMap).collect(Collectors.toList());
    }

    public List<Map<String, Object>> getAllFeedback() {
        return feedbackRepo.findAllByOrderByCreatedAtDesc()
                .stream().map(this::toMap).collect(Collectors.toList());
    }

    @Transactional
    public void deleteFeedback(Long id) {
        Feedback f = feedbackRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Feedback not found."));
        feedbackRepo.delete(f);
    }

    private Map<String, Object> toMap(Feedback f) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", f.getId());
        m.put("bookingId", f.getBooking().getId());
        m.put("bookingCode", f.getBooking().getBookingCode());
        m.put("customerName", f.getCustomer().getFullName());
        m.put("vehicleId", f.getVehicle().getId());
        m.put("vehicleName", f.getVehicle().getName());
        m.put("rating", f.getRating());
        m.put("comment", f.getComment());
        m.put("createdAt", f.getCreatedAt());
        return m;
    }
}
