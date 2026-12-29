package com.vehiclerental.repository;

import com.vehiclerental.entity.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
    Optional<Feedback> findByBookingId(Long bookingId);
    boolean existsByBookingId(Long bookingId);
    List<Feedback> findByVehicleIdOrderByCreatedAtDesc(Long vehicleId);
    List<Feedback> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
    List<Feedback> findAllByOrderByCreatedAtDesc();

    @Query("SELECT COALESCE(AVG(f.rating), 0) FROM Feedback f WHERE f.vehicle.id = :vehicleId")
    Double averageRatingByVehicleId(@Param("vehicleId") Long vehicleId);

    long countByVehicleId(Long vehicleId);
}
