package com.vehiclerental.service;

import com.vehiclerental.entity.Offer;
import com.vehiclerental.exception.ResourceNotFoundException;
import com.vehiclerental.repository.OfferRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class OfferService {

    private final OfferRepository offerRepo;

    public OfferService(OfferRepository offerRepo) {
        this.offerRepo = offerRepo;
    }

    public List<Offer> getActiveOffers() {
        return offerRepo.findByActiveTrueAndValidUntilGreaterThanEqualOrderByFeaturedDescIdAsc(LocalDate.now());
    }

    public List<Offer> getAllOffers() {
        return offerRepo.findAllByOrderByFeaturedDescCreatedAtDesc();
    }

    @Transactional
    public Offer create(Offer req) {
        Offer o = new Offer();
        copy(o, req);
        return offerRepo.save(o);
    }

    @Transactional
    public Offer update(Long id, Offer req) {
        Offer o = offerRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Offer not found with ID: " + id));
        copy(o, req);
        return offerRepo.save(o);
    }

    @Transactional
    public void delete(Long id) {
        Offer o = offerRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Offer not found with ID: " + id));
        offerRepo.delete(o);
    }

    private void copy(Offer target, Offer src) {
        target.setTitle(src.getTitle().trim());
        target.setBadge(src.getBadge().trim().toUpperCase());
        target.setOfferType(src.getOfferType() == null || src.getOfferType().isBlank() ? "COMBO" : src.getOfferType().trim().toUpperCase());
        target.setDiscountLabel(src.getDiscountLabel().trim());
        target.setDescription(src.getDescription().trim());
        target.setPerks(src.getPerks() == null ? null : src.getPerks().trim());
        target.setCouponCode(src.getCouponCode() == null || src.getCouponCode().isBlank() ? null : src.getCouponCode().trim().toUpperCase());
        target.setTheme(src.getTheme() == null || src.getTheme().isBlank() ? "blue" : src.getTheme().trim().toLowerCase());
        target.setValidUntil(src.getValidUntil());
        target.setFeatured(src.isFeatured());
        target.setActive(src.isActive());
    }
}
