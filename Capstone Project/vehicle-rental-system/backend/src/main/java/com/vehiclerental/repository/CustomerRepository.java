package com.vehiclerental.repository;

import com.vehiclerental.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByDrivingLicenseNumberIgnoreCase(String licenseNumber);

    @Query("SELECT c FROM Customer c WHERE " +
           "(:q IS NULL OR :q = '' OR LOWER(c.fullName) LIKE LOWER(CONCAT('%', :q, '%')) " +
           "OR LOWER(c.email) LIKE LOWER(CONCAT('%', :q, '%')) " +
           "OR LOWER(c.phone) LIKE LOWER(CONCAT('%', :q, '%')) " +
           "OR LOWER(COALESCE(c.drivingLicenseNumber, '')) LIKE LOWER(CONCAT('%', :q, '%'))) " +
           "ORDER BY c.createdAt DESC")
    List<Customer> search(@Param("q") String q);
}
