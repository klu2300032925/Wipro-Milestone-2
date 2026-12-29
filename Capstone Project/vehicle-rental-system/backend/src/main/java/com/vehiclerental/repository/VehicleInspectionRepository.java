package com.vehiclerental.repository;

import com.vehiclerental.entity.VehicleInspection;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface VehicleInspectionRepository extends JpaRepository<VehicleInspection, Long> {
    List<VehicleInspection> findByBookingIdOrderByInspectedAtDesc(Long bookingId);
    Optional<VehicleInspection> findFirstByBookingIdAndInspectionTypeOrderByInspectedAtDesc(Long bookingId, String inspectionType);
    List<VehicleInspection> findAllByOrderByInspectedAtDesc();
}
