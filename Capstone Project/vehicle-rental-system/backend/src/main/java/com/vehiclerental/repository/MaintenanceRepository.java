package com.vehiclerental.repository;

import com.vehiclerental.entity.Maintenance;
import com.vehiclerental.entity.enums.MaintenanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface MaintenanceRepository extends JpaRepository<Maintenance, Long> {
    List<Maintenance> findAllByOrderByServiceDateDescCreatedAtDesc();
    List<Maintenance> findByVehicleIdOrderByServiceDateDesc(Long vehicleId);
    List<Maintenance> findByStatusOrderByServiceDateDesc(MaintenanceStatus status);
    boolean existsByVehicleId(Long vehicleId);

    @Query("SELECT COUNT(m) FROM Maintenance m WHERE m.vehicle.id = :vehicleId " +
           "AND m.status = com.vehiclerental.entity.enums.MaintenanceStatus.IN_PROGRESS")
    long countInProgressByVehicleId(@Param("vehicleId") Long vehicleId);

    @Query("SELECT COALESCE(SUM(m.cost), 0) FROM Maintenance m WHERE m.status <> com.vehiclerental.entity.enums.MaintenanceStatus.CANCELLED")
    BigDecimal sumTotalMaintenanceCost();
}
