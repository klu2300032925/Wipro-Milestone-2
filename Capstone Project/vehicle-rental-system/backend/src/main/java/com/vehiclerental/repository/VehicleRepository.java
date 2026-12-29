package com.vehiclerental.repository;

import com.vehiclerental.entity.Vehicle;
import com.vehiclerental.entity.enums.VehicleStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    boolean existsByRegistrationNumberIgnoreCase(String registrationNumber);
    boolean existsByBrandId(Long brandId);
    boolean existsByCategoryId(Long categoryId);
    long countByStatus(VehicleStatus status);
    List<Vehicle> findAllByOrderByCreatedAtDesc();

    @Query("SELECT v FROM Vehicle v WHERE " +
           "(:q IS NULL OR :q = '' OR LOWER(v.name) LIKE LOWER(CONCAT('%', :q, '%')) " +
           "OR LOWER(v.model) LIKE LOWER(CONCAT('%', :q, '%')) " +
           "OR LOWER(v.brand.name) LIKE LOWER(CONCAT('%', :q, '%')) " +
           "OR LOWER(v.category.name) LIKE LOWER(CONCAT('%', :q, '%')) " +
           "OR LOWER(COALESCE(v.subType, '')) LIKE LOWER(CONCAT('%', :q, '%')) " +
           "OR LOWER(v.registrationNumber) LIKE LOWER(CONCAT('%', :q, '%'))) " +
           "AND (:categoryId IS NULL OR v.category.id = :categoryId) " +
           "AND (:brandId IS NULL OR v.brand.id = :brandId) " +
           "AND (:fuelType IS NULL OR :fuelType = '' OR LOWER(v.fuelType) = LOWER(:fuelType)) " +
           "AND (:transmission IS NULL OR :transmission = '' OR LOWER(v.transmission) = LOWER(:transmission)) " +
           "AND (:minSeats IS NULL OR v.seatingCapacity >= :minSeats) " +
           "AND (:maxDailyPrice IS NULL OR v.dailyPrice <= :maxDailyPrice) " +
           "AND (:status IS NULL OR v.status = :status) " +
           "ORDER BY v.createdAt DESC")
    List<Vehicle> searchVehicles(
            @Param("q") String q,
            @Param("categoryId") Long categoryId,
            @Param("brandId") Long brandId,
            @Param("fuelType") String fuelType,
            @Param("transmission") String transmission,
            @Param("minSeats") Integer minSeats,
            @Param("maxDailyPrice") BigDecimal maxDailyPrice,
            @Param("status") VehicleStatus status
    );
}
