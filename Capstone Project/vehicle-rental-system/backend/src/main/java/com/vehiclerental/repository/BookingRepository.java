package com.vehiclerental.repository;

import com.vehiclerental.entity.Booking;
import com.vehiclerental.entity.enums.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    Optional<Booking> findByBookingCode(String bookingCode);
    List<Booking> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
    List<Booking> findAllByOrderByCreatedAtDesc();
    List<Booking> findByStatusOrderByCreatedAtDesc(BookingStatus status);
    long countByStatus(BookingStatus status);
    long countByCustomerId(Long customerId);
    long countByCustomerIdAndStatus(Long customerId, BookingStatus status);
    boolean existsByVehicleId(Long vehicleId);
    boolean existsByCustomerId(Long customerId);

    @Query("SELECT COUNT(b) FROM Booking b WHERE b.vehicle.id = :vehicleId " +
           "AND b.status IN (com.vehiclerental.entity.enums.BookingStatus.PENDING, " +
           "com.vehiclerental.entity.enums.BookingStatus.CONFIRMED, " +
           "com.vehiclerental.entity.enums.BookingStatus.ACTIVE) " +
           "AND (:excludeBookingId IS NULL OR b.id <> :excludeBookingId) " +
           "AND b.pickupDatetime < :returnDt AND b.returnDatetime > :pickupDt")
    long countOverlappingBookings(
            @Param("vehicleId") Long vehicleId,
            @Param("pickupDt") LocalDateTime pickupDt,
            @Param("returnDt") LocalDateTime returnDt,
            @Param("excludeBookingId") Long excludeBookingId
    );

    @Query("SELECT COUNT(b) FROM Booking b WHERE b.vehicle.id = :vehicleId " +
           "AND b.status IN (com.vehiclerental.entity.enums.BookingStatus.CONFIRMED, " +
           "com.vehiclerental.entity.enums.BookingStatus.ACTIVE)")
    long countActiveOrConfirmedByVehicle(@Param("vehicleId") Long vehicleId);

    @Query("SELECT b FROM Booking b WHERE b.vehicle.id = :vehicleId " +
           "AND b.status IN (com.vehiclerental.entity.enums.BookingStatus.PENDING, " +
           "com.vehiclerental.entity.enums.BookingStatus.CONFIRMED, " +
           "com.vehiclerental.entity.enums.BookingStatus.ACTIVE) " +
           "AND b.returnDatetime > :now ORDER BY b.pickupDatetime ASC")
    List<Booking> findUpcomingBookingsForVehicle(@Param("vehicleId") Long vehicleId, @Param("now") LocalDateTime now);

    @Query("SELECT b FROM Booking b WHERE " +
           "(:status IS NULL OR b.status = :status) " +
           "AND (:q IS NULL OR :q = '' OR LOWER(b.bookingCode) LIKE LOWER(CONCAT('%', :q, '%')) " +
           "OR LOWER(b.customer.fullName) LIKE LOWER(CONCAT('%', :q, '%')) " +
           "OR LOWER(b.customer.email) LIKE LOWER(CONCAT('%', :q, '%')) " +
           "OR LOWER(b.vehicle.name) LIKE LOWER(CONCAT('%', :q, '%')) " +
           "OR LOWER(b.vehicle.registrationNumber) LIKE LOWER(CONCAT('%', :q, '%'))) " +
           "ORDER BY b.createdAt DESC")
    List<Booking> search(@Param("status") BookingStatus status, @Param("q") String q);
}
