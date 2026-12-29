package com.vehiclerental.repository;

import com.vehiclerental.entity.BookingExtension;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BookingExtensionRepository extends JpaRepository<BookingExtension, Long> {
    List<BookingExtension> findAllByOrderByCreatedAtDesc();
    List<BookingExtension> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
    List<BookingExtension> findByBookingIdOrderByCreatedAtDesc(Long bookingId);
}
