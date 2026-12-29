package com.vehiclerental.controller;

import com.vehiclerental.dto.BookingDtos.PriceCalculationResponse;
import com.vehiclerental.dto.VehicleDtos.VehicleResponse;
import com.vehiclerental.entity.Coupon;
import com.vehiclerental.entity.Offer;
import com.vehiclerental.entity.VehicleBrand;
import com.vehiclerental.entity.VehicleCategory;
import com.vehiclerental.entity.enums.RentalMode;
import com.vehiclerental.entity.enums.VehicleStatus;
import com.vehiclerental.service.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class PublicCatalogController {

    private final VehicleService vehicleService;
    private final CategoryBrandService categoryBrandService;
    private final BookingService bookingService;
    private final CouponService couponService;
    private final ReportService reportService;
    private final OfferService offerService;

    public PublicCatalogController(VehicleService vehicleService,
                                   CategoryBrandService categoryBrandService,
                                   BookingService bookingService,
                                   CouponService couponService,
                                   ReportService reportService,
                                   OfferService offerService) {
        this.vehicleService = vehicleService;
        this.categoryBrandService = categoryBrandService;
        this.bookingService = bookingService;
        this.couponService = couponService;
        this.reportService = reportService;
        this.offerService = offerService;
    }

    @GetMapping("/offers")
    public ResponseEntity<List<Offer>> activeOffers() {
        return ResponseEntity.ok(offerService.getActiveOffers());
    }

    @GetMapping("/coupons/active")
    public ResponseEntity<List<Map<String, Object>>> activeCoupons() {
        LocalDate today = LocalDate.now();
        List<Map<String, Object>> list = couponService.getAll().stream()
                .filter(c -> c.isActive()
                        && !today.isBefore(c.getValidFrom())
                        && !today.isAfter(c.getValidUntil())
                        && (c.getUsageLimit() == null || c.getUsedCount() < c.getUsageLimit()))
                .map(c -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("code", c.getCode());
                    m.put("description", c.getDescription());
                    m.put("discountType", c.getDiscountType().name());
                    m.put("discountValue", c.getDiscountValue());
                    m.put("minBookingAmount", c.getMinBookingAmount());
                    m.put("maxDiscountAmount", c.getMaxDiscountAmount());
                    return m;
                }).collect(Collectors.toList());
        return ResponseEntity.ok(list);
    }

    @GetMapping("/stats/public")
    public ResponseEntity<Map<String, Object>> publicStats() {
        return ResponseEntity.ok(reportService.getPublicStats());
    }

    @GetMapping("/categories")
    public ResponseEntity<List<VehicleCategory>> categories() {
        return ResponseEntity.ok(categoryBrandService.getActiveCategories());
    }

    @GetMapping("/brands")
    public ResponseEntity<List<VehicleBrand>> brands() {
        return ResponseEntity.ok(categoryBrandService.getActiveBrands());
    }

    @GetMapping("/vehicles")
    public ResponseEntity<List<VehicleResponse>> listVehicles(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long brandId,
            @RequestParam(required = false) String fuelType,
            @RequestParam(required = false) String transmission,
            @RequestParam(required = false) Integer minSeats,
            @RequestParam(required = false) BigDecimal maxDailyPrice,
            @RequestParam(required = false) VehicleStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime pickupDatetime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime returnDatetime,
            @RequestParam(required = false) String sortBy
    ) {
        return ResponseEntity.ok(vehicleService.search(q, categoryId, brandId, fuelType,
                transmission, minSeats, maxDailyPrice, status, pickupDatetime, returnDatetime, sortBy));
    }

    @GetMapping("/vehicles/{id}")
    public ResponseEntity<VehicleResponse> getVehicle(@PathVariable Long id) {
        return ResponseEntity.ok(vehicleService.getById(id));
    }

    @GetMapping("/vehicles/{id}/availability")
    public ResponseEntity<Map<String, Object>> checkAvailability(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime pickupDatetime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime returnDatetime
    ) {
        return ResponseEntity.ok(bookingService.checkAvailability(id, pickupDatetime, returnDatetime));
    }

    @GetMapping("/vehicles/{id}/blocked-slots")
    public ResponseEntity<List<Map<String, Object>>> blockedSlots(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.getUpcomingBlockedSlots(id));
    }

    @GetMapping("/vehicles/{id}/calculate")
    public ResponseEntity<PriceCalculationResponse> calculatePrice(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime pickupDatetime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime returnDatetime,
            @RequestParam(defaultValue = "DAILY") RentalMode rentalMode,
            @RequestParam(required = false) String couponCode,
            @RequestParam(defaultValue = "false") boolean unlimitedMileage
    ) {
        return ResponseEntity.ok(bookingService.calculatePrice(id, pickupDatetime, returnDatetime, rentalMode, couponCode, unlimitedMileage));
    }

    @GetMapping("/coupons/validate")
    public ResponseEntity<Map<String, Object>> validateCoupon(
            @RequestParam String code,
            @RequestParam BigDecimal amount
    ) {
        Coupon c = couponService.validateForAmount(code, amount);
        BigDecimal discount = couponService.calculateDiscount(c, amount);
        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("valid", true);
        resp.put("code", c.getCode());
        resp.put("description", c.getDescription());
        resp.put("discountType", c.getDiscountType().name());
        resp.put("discountValue", c.getDiscountValue());
        resp.put("discountAmount", discount);
        return ResponseEntity.ok(resp);
    }
}
