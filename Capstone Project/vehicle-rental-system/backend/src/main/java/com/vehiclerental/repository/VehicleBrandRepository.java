package com.vehiclerental.repository;

import com.vehiclerental.entity.VehicleBrand;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface VehicleBrandRepository extends JpaRepository<VehicleBrand, Long> {
    Optional<VehicleBrand> findByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCase(String name);
    List<VehicleBrand> findByActiveTrueOrderByNameAsc();
    List<VehicleBrand> findAllByOrderByNameAsc();
}
