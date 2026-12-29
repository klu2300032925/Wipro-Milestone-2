package com.vehiclerental.repository;

import com.vehiclerental.entity.VehicleCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface VehicleCategoryRepository extends JpaRepository<VehicleCategory, Long> {
    Optional<VehicleCategory> findByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCase(String name);
    List<VehicleCategory> findByActiveTrueOrderByNameAsc();
    List<VehicleCategory> findAllByOrderByNameAsc();
}
