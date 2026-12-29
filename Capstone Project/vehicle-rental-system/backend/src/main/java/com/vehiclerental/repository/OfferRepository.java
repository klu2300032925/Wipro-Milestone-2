package com.vehiclerental.repository;

import com.vehiclerental.entity.Offer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface OfferRepository extends JpaRepository<Offer, Long> {
    List<Offer> findByActiveTrueAndValidUntilGreaterThanEqualOrderByFeaturedDescIdAsc(LocalDate today);
    List<Offer> findAllByOrderByFeaturedDescCreatedAtDesc();
}
