package com.vehiclerental.repository;

import com.vehiclerental.entity.RentalCharge;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface RentalChargeRepository extends JpaRepository<RentalCharge, Long> {
    Optional<RentalCharge> findByBookingId(Long bookingId);
}
