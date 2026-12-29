package com.vehiclerental.repository;

import com.vehiclerental.entity.VehicleReturn;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface VehicleReturnRepository extends JpaRepository<VehicleReturn, Long> {
    Optional<VehicleReturn> findByBookingId(Long bookingId);
    boolean existsByBookingId(Long bookingId);
}
