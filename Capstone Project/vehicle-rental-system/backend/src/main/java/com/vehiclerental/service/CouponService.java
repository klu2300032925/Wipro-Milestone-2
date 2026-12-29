package com.vehiclerental.service;

import com.vehiclerental.dto.OperationsDtos.CouponRequest;
import com.vehiclerental.entity.Coupon;
import com.vehiclerental.entity.enums.DiscountType;
import com.vehiclerental.exception.BadRequestException;
import com.vehiclerental.exception.ConflictException;
import com.vehiclerental.exception.ResourceNotFoundException;
import com.vehiclerental.repository.CouponRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
public class CouponService {

    private final CouponRepository couponRepo;

    public CouponService(CouponRepository couponRepo) {
        this.couponRepo = couponRepo;
    }

    public List<Coupon> getAll() {
        return couponRepo.findAllByOrderByCreatedAtDesc();
    }

    public Coupon getById(Long id) {
        return couponRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Coupon not found."));
    }

    @Transactional
    public Coupon create(CouponRequest req) {
        String code = req.getCode().trim().toUpperCase();
        if (couponRepo.existsByCodeIgnoreCase(code)) {
            throw new ConflictException("Coupon code '" + code + "' already exists.");
        }
        validateDatesAndValue(req);
        Coupon c = new Coupon();
        applyFields(c, req, code);
        return couponRepo.save(c);
    }

    @Transactional
    public Coupon update(Long id, CouponRequest req) {
        Coupon c = getById(id);
        String code = req.getCode().trim().toUpperCase();
        if (!c.getCode().equalsIgnoreCase(code) && couponRepo.existsByCodeIgnoreCase(code)) {
            throw new ConflictException("Coupon code '" + code + "' already exists.");
        }
        validateDatesAndValue(req);
        applyFields(c, req, code);
        return couponRepo.save(c);
    }

    @Transactional
    public void delete(Long id) {
        Coupon c = getById(id);
        couponRepo.delete(c);
    }

    public Coupon validateForAmount(String code, BigDecimal baseAmount) {
        if (code == null || code.isBlank()) return null;
        String cleaned = code.replaceAll("[\\s\\u00A0\\u200B]+", "").toUpperCase();
        if (cleaned.isEmpty()) return null;
        Coupon c = couponRepo.findByCodeIgnoreCase(cleaned)
                .orElseThrow(() -> new BadRequestException("Invalid coupon code: " + cleaned));
        if (!c.isActive()) {
            throw new BadRequestException("Coupon " + c.getCode() + " is currently inactive.");
        }
        LocalDate today = LocalDate.now();
        if (today.isBefore(c.getValidFrom()) || today.isAfter(c.getValidUntil())) {
            throw new BadRequestException("Coupon " + c.getCode() + " is expired or not yet valid.");
        }
        if (c.getUsageLimit() != null && c.getUsedCount() >= c.getUsageLimit()) {
            throw new BadRequestException("Coupon " + c.getCode() + " has reached its usage limit.");
        }
        if (baseAmount.compareTo(c.getMinBookingAmount()) < 0) {
            BigDecimal diff = c.getMinBookingAmount().subtract(baseAmount).setScale(2, RoundingMode.HALF_UP);
            throw new BadRequestException("Add ₹" + diff + " more (min ₹" + c.getMinBookingAmount().setScale(2, RoundingMode.HALF_UP)
                    + ") to apply coupon " + c.getCode() + " — e.g. increase rental days/hours.");
        }
        return c;
    }

    public BigDecimal calculateDiscount(Coupon coupon, BigDecimal baseAmount) {
        if (coupon == null) return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        BigDecimal discount;
        if (coupon.getDiscountType() == DiscountType.PERCENTAGE) {
            discount = baseAmount.multiply(coupon.getDiscountValue())
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        } else {
            discount = coupon.getDiscountValue().setScale(2, RoundingMode.HALF_UP);
        }
        if (coupon.getMaxDiscountAmount() != null && discount.compareTo(coupon.getMaxDiscountAmount()) > 0) {
            discount = coupon.getMaxDiscountAmount().setScale(2, RoundingMode.HALF_UP);
        }
        if (discount.compareTo(baseAmount) > 0) {
            discount = baseAmount.setScale(2, RoundingMode.HALF_UP);
        }
        return discount;
    }

    private void validateDatesAndValue(CouponRequest req) {
        if (req.getValidUntil().isBefore(req.getValidFrom())) {
            throw new BadRequestException("Valid until date must be on or after valid from date.");
        }
        if (req.getDiscountType() == DiscountType.PERCENTAGE
                && req.getDiscountValue().compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new BadRequestException("Percentage discount cannot exceed 100%.");
        }
    }

    private void applyFields(Coupon c, CouponRequest req, String code) {
        c.setCode(code);
        c.setDescription(req.getDescription());
        c.setDiscountType(req.getDiscountType());
        c.setDiscountValue(req.getDiscountValue());
        c.setMinBookingAmount(req.getMinBookingAmount() == null ? BigDecimal.ZERO : req.getMinBookingAmount());
        c.setMaxDiscountAmount(req.getMaxDiscountAmount());
        c.setValidFrom(req.getValidFrom());
        c.setValidUntil(req.getValidUntil());
        c.setUsageLimit(req.getUsageLimit());
        if (req.getActive() != null) c.setActive(req.getActive());
    }
}
