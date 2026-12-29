package com.vehiclerental.service;

import com.vehiclerental.dto.BookingDtos.*;
import com.vehiclerental.entity.*;
import com.vehiclerental.entity.enums.*;
import com.vehiclerental.exception.BadRequestException;
import com.vehiclerental.exception.ConflictException;
import com.vehiclerental.exception.ResourceNotFoundException;
import com.vehiclerental.exception.UnauthorizedException;
import com.vehiclerental.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class BookingService {

    private final BookingRepository bookingRepo;
    private final RentalChargeRepository chargeRepo;
    private final VehicleRepository vehicleRepo;
    private final CustomerRepository customerRepo;
    private final AdminRepository adminRepo;
    private final PaymentRepository paymentRepo;
    private final VehicleReturnRepository returnRepo;
    private final CouponRepository couponRepo;
    private final CouponService couponService;
    private final MaintenanceRepository maintenanceRepo;
    private final CategoryPolicyRepository policyRepo;
    private final VehicleInspectionRepository inspectionRepo;
    private final NotificationService notificationService;

    @Value("${app.rental.tax-rate:0.10}")
    private BigDecimal taxRate;

    @Value("${app.rental.late-fee-multiplier:1.50}")
    private BigDecimal lateFeeMultiplier;

    @Value("${app.rental.grace-period-minutes:30}")
    private long gracePeriodMinutes;

    public BookingService(BookingRepository bookingRepo,
                          RentalChargeRepository chargeRepo,
                          VehicleRepository vehicleRepo,
                          CustomerRepository customerRepo,
                          AdminRepository adminRepo,
                          PaymentRepository paymentRepo,
                          VehicleReturnRepository returnRepo,
                          CouponRepository couponRepo,
                          CouponService couponService,
                          MaintenanceRepository maintenanceRepo,
                          CategoryPolicyRepository policyRepo,
                          VehicleInspectionRepository inspectionRepo,
                          NotificationService notificationService) {
        this.bookingRepo = bookingRepo;
        this.chargeRepo = chargeRepo;
        this.vehicleRepo = vehicleRepo;
        this.customerRepo = customerRepo;
        this.adminRepo = adminRepo;
        this.paymentRepo = paymentRepo;
        this.returnRepo = returnRepo;
        this.couponRepo = couponRepo;
        this.couponService = couponService;
        this.maintenanceRepo = maintenanceRepo;
        this.policyRepo = policyRepo;
        this.inspectionRepo = inspectionRepo;
        this.notificationService = notificationService;
    }

    public Map<String, Object> checkAvailability(Long vehicleId, LocalDateTime pickupDt, LocalDateTime returnDt) {
        Vehicle v = vehicleRepo.findById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found."));
        validateDateRange(pickupDt, returnDt, false);

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("vehicleId", v.getId());
        res.put("vehicleName", v.getName());
        res.put("vehicleStatus", v.getStatus().name());

        if (v.getStatus() == VehicleStatus.MAINTENANCE) {
            res.put("available", false);
            res.put("message", "This vehicle is currently under maintenance and cannot be booked.");
            return res;
        }
        long overlaps = bookingRepo.countOverlappingBookings(vehicleId, pickupDt, returnDt, null);
        if (overlaps > 0) {
            res.put("available", false);
            res.put("message", "Selected dates overlap with an existing booking. Please choose different dates.");
        } else {
            res.put("available", true);
            res.put("message", "Vehicle is available for your selected dates and times!");
        }
        return res;
    }

    public List<Map<String, Object>> getUpcomingBlockedSlots(Long vehicleId) {
        return bookingRepo.findUpcomingBookingsForVehicle(vehicleId, LocalDateTime.now()).stream()
                .map(b -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("pickupDatetime", b.getPickupDatetime());
                    m.put("returnDatetime", b.getReturnDatetime());
                    m.put("status", b.getStatus().name());
                    return m;
                }).collect(Collectors.toList());
    }

    public PriceCalculationResponse calculatePrice(Long vehicleId, LocalDateTime pickupDt,
                                                   LocalDateTime returnDt, RentalMode mode, String couponCode) {
        return calculatePrice(vehicleId, pickupDt, returnDt, mode, couponCode, false);
    }

    public PriceCalculationResponse calculatePrice(Long vehicleId, LocalDateTime pickupDt,
                                                   LocalDateTime returnDt, RentalMode mode,
                                                   String couponCode, boolean unlimitedMileage) {
        Vehicle v = vehicleRepo.findById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found."));
        validateDateRange(pickupDt, returnDt, false);

        long totalMinutes = Duration.between(pickupDt, returnDt).toMinutes();
        int units;
        String billingUnit;
        BigDecimal unitRate;

        if (mode == RentalMode.HOURLY) {
            units = (int) Math.max(1, (long) Math.ceil(totalMinutes / 60.0));
            billingUnit = "HOURS";
            unitRate = v.getHourlyPrice();
        } else {
            units = (int) Math.max(1, (long) Math.ceil(totalMinutes / (60.0 * 24.0)));
            billingUnit = "DAYS";
            unitRate = v.getDailyPrice();
        }

        CategoryPolicy policy = policyRepo.findByCategoryId(v.getCategory().getId()).orElse(null);
        int daysForAddon = (int) Math.max(1, (long) Math.ceil(totalMinutes / (60.0 * 24.0)));
        BigDecimal unlimitedFee = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        if (unlimitedMileage && policy != null && policy.isUnlimitedMileageAvailable()) {
            unlimitedFee = policy.getUnlimitedMileageDailyFee()
                    .multiply(BigDecimal.valueOf(daysForAddon)).setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal baseAmount = unitRate.multiply(BigDecimal.valueOf(units)).setScale(2, RoundingMode.HALF_UP);
        Coupon coupon = null;
        BigDecimal discountAmount = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        if (couponCode != null && !couponCode.isBlank()) {
            coupon = couponService.validateForAmount(couponCode, baseAmount);
            discountAmount = couponService.calculateDiscount(coupon, baseAmount);
        }

        BigDecimal subtotalWithAddon = baseAmount.add(unlimitedFee);
        BigDecimal taxable = subtotalWithAddon.subtract(discountAmount).max(BigDecimal.ZERO);
        BigDecimal taxAmount = taxable.multiply(taxRate).setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalAmount = taxable.add(taxAmount).setScale(2, RoundingMode.HALF_UP);

        BigDecimal originalTaxAmount = subtotalWithAddon.multiply(taxRate).setScale(2, RoundingMode.HALF_UP);
        BigDecimal originalTotalAmount = subtotalWithAddon.add(originalTaxAmount).setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalSavings = originalTotalAmount.subtract(totalAmount).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);

        boolean available = v.getStatus() != VehicleStatus.MAINTENANCE
                && bookingRepo.countOverlappingBookings(vehicleId, pickupDt, returnDt, null) == 0;

        PriceCalculationResponse resp = new PriceCalculationResponse();
        resp.setVehicleId(v.getId());
        resp.setVehicleName(v.getName());
        resp.setRentalMode(mode);
        resp.setBillingUnit(billingUnit);
        resp.setUnitsBilled(units);
        resp.setUnitRate(unitRate);
        resp.setBaseAmount(baseAmount);
        resp.setCouponCode(coupon != null ? coupon.getCode() : null);
        resp.setDiscountAmount(discountAmount);
        resp.setTaxRate(taxRate);
        resp.setTaxAmount(taxAmount);
        resp.setTotalAmount(totalAmount);
        resp.setOriginalTaxAmount(originalTaxAmount);
        resp.setOriginalTotalAmount(originalTotalAmount);
        resp.setTotalSavings(totalSavings);
        resp.setUnlimitedMileageFee(unlimitedFee);
        if (policy != null) {
            resp.setSecurityDeposit(policy.getSecurityDeposit());
            resp.setUnlimitedMileageAvailable(policy.isUnlimitedMileageAvailable());
            resp.setDailyKmLimit(policy.getDailyKmLimit());
            resp.setExtraKmRate(policy.getExtraKmRate());
            resp.setMinDriverAge(policy.getMinDriverAge());
            resp.setFreeCancelHoursBefore(policy.getFreeCancelHoursBefore());
            resp.setCancelPenaltyPercent(policy.getCancelPenaltyPercent());
            resp.setSafetyRules(policy.getSafetyRules());
        } else {
            resp.setSecurityDeposit(BigDecimal.ZERO);
            resp.setUnlimitedMileageAvailable(false);
        }
        resp.setAvailable(available);
        resp.setAvailabilityMessage(available
                ? "Vehicle is available for your selected dates."
                : (v.getStatus() == VehicleStatus.MAINTENANCE
                    ? "Vehicle is under maintenance."
                    : "Selected dates overlap with an existing booking."));
        return resp;
    }

    @Transactional
    public BookingResponse createBooking(Long customerId, CreateBookingRequest req) {
        Customer customer = customerRepo.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found."));
        Vehicle vehicle = vehicleRepo.findById(req.getVehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found."));

        validateDateRange(req.getPickupDatetime(), req.getReturnDatetime(), true);

        if (vehicle.getStatus() == VehicleStatus.MAINTENANCE) {
            throw new ConflictException("This vehicle is currently under maintenance and cannot be booked.");
        }
        long overlaps = bookingRepo.countOverlappingBookings(
                vehicle.getId(), req.getPickupDatetime(), req.getReturnDatetime(), null);
        if (overlaps > 0) {
            throw new ConflictException("This vehicle is already booked for the selected date and time range.");
        }

        boolean wantUnlimited = Boolean.TRUE.equals(req.getUnlimitedMileage());
        PriceCalculationResponse calc = calculatePrice(
                vehicle.getId(), req.getPickupDatetime(), req.getReturnDatetime(),
                req.getRentalMode(), req.getCouponCode(), wantUnlimited
        );

        Coupon coupon = null;
        if (calc.getCouponCode() != null) {
            coupon = couponRepo.findByCodeIgnoreCase(calc.getCouponCode()).orElse(null);
            if (coupon != null) {
                coupon.setUsedCount(coupon.getUsedCount() + 1);
                couponRepo.save(coupon);
            }
        }

        Booking b = new Booking();
        b.setBookingCode(generateBookingCode());
        b.setCustomer(customer);
        b.setVehicle(vehicle);
        b.setCoupon(coupon);
        b.setPickupDatetime(req.getPickupDatetime());
        b.setReturnDatetime(req.getReturnDatetime());
        b.setPickupLocation(req.getPickupLocation().trim());
        b.setDropoffLocation(req.getDropoffLocation().trim());
        b.setRentalMode(req.getRentalMode());
        b.setStatus(BookingStatus.PENDING);
        b.setNotes(req.getNotes());
        b.setUnlimitedMileage(wantUnlimited && calc.isUnlimitedMileageAvailable());
        b.setTermsAccepted(Boolean.TRUE.equals(req.getTermsAccepted()));
        if (b.isTermsAccepted()) b.setTermsAcceptedAt(LocalDateTime.now());
        b = bookingRepo.save(b);

        RentalCharge charge = new RentalCharge();
        charge.setBooking(b);
        charge.setBillingUnit(calc.getBillingUnit());
        charge.setUnitsBilled(calc.getUnitsBilled());
        charge.setUnitRate(calc.getUnitRate());
        charge.setBaseAmount(calc.getBaseAmount());
        charge.setUnlimitedMileageFee(calc.getUnlimitedMileageFee() != null ? calc.getUnlimitedMileageFee() : BigDecimal.ZERO);
        charge.setDiscountAmount(calc.getDiscountAmount());
        charge.setLateFee(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        charge.setDamageFee(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        charge.setFuelCharge(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        charge.setExcessKmCharge(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        charge.setExtraKm(0);
        charge.setSecurityDeposit(calc.getSecurityDeposit() != null ? calc.getSecurityDeposit() : BigDecimal.ZERO);
        charge.setDepositStatus(charge.getSecurityDeposit().compareTo(BigDecimal.ZERO) > 0 ? "NOT_COLLECTED" : "NONE");
        charge.setTaxAmount(calc.getTaxAmount());
        charge.setTotalAmount(calc.getTotalAmount());
        charge = chargeRepo.save(charge);
        b.setRentalCharge(charge);

        notificationService.notifyCustomer(
                customer.getId(),
                "Booking Created: " + b.getBookingCode(),
                "Your reservation for " + vehicle.getName() + " (₹" + charge.getTotalAmount() + ") is created. Complete payment to auto-confirm instantly.",
                "BOOKING",
                b.getBookingCode()
        );
        notificationService.notifyAllAdmins(
                "New Booking: " + b.getBookingCode(),
                customer.getFullName() + " booked " + vehicle.getName() + " for ₹" + charge.getTotalAmount(),
                "BOOKING",
                b.getBookingCode()
        );

        return toResponse(b);
    }

    public List<BookingResponse> getCustomerBookings(Long customerId) {
        return bookingRepo.findByCustomerIdOrderByCreatedAtDesc(customerId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public BookingResponse getCustomerBooking(Long customerId, Long bookingId) {
        Booking b = findEntity(bookingId);
        if (!b.getCustomer().getId().equals(customerId)) {
            throw new UnauthorizedException("You can only view your own bookings.");
        }
        return toResponse(b);
    }

    @Transactional
    public BookingResponse cancelCustomerBooking(Long customerId, Long bookingId, String reason) {
        Booking b = findEntity(bookingId);
        if (!b.getCustomer().getId().equals(customerId)) {
            throw new UnauthorizedException("You can only cancel your own bookings.");
        }
        if (b.getStatus() != BookingStatus.PENDING && b.getStatus() != BookingStatus.CONFIRMED) {
            throw new BadRequestException("Only PENDING or CONFIRMED bookings can be cancelled.");
        }
        applyCancellationPolicy(b, reason, false);
        bookingRepo.save(b);
        syncVehicleStatus(b.getVehicle());
        return toResponse(b);
    }

    private void applyCancellationPolicy(Booking b, String reason, boolean byAdmin) {
        CategoryPolicy policy = policyRepo.findByCategoryId(b.getVehicle().getCategory().getId()).orElse(null);
        int freeHours = policy != null ? policy.getFreeCancelHoursBefore() : 24;
        BigDecimal penaltyPct = policy != null ? policy.getCancelPenaltyPercent() : BigDecimal.valueOf(20);
        long hoursUntilPickup = Duration.between(LocalDateTime.now(), b.getPickupDatetime()).toHours();

        BigDecimal paid = paymentRepo.sumPaidByBookingId(b.getId());
        if (paid == null) paid = BigDecimal.ZERO;
        paid = paid.setScale(2, RoundingMode.HALF_UP);

        BigDecimal cancelFee = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        if (!byAdmin && hoursUntilPickup < freeHours && paid.compareTo(BigDecimal.ZERO) > 0) {
            cancelFee = paid.multiply(penaltyPct).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        }
        BigDecimal refund = paid.subtract(cancelFee).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);

        b.setStatus(BookingStatus.CANCELLED);
        b.setCancelledAt(LocalDateTime.now());
        b.setCancellationFee(cancelFee);
        b.setRefundAmount(refund);
        b.setRefundStatus(paid.compareTo(BigDecimal.ZERO) > 0 ? "PENDING" : "NOT_APPLICABLE");
        if (reason != null && !reason.isBlank()) {
            b.setRejectionReason((byAdmin ? "Cancelled by admin: " : "Cancelled by customer: ") + reason.trim());
        }
        if (b.getRentalCharge() != null && "HELD".equals(b.getRentalCharge().getDepositStatus())) {
            b.getRentalCharge().setDepositStatus("REFUNDED");
            b.getRentalCharge().setDepositRefundedAmount(b.getRentalCharge().getSecurityDeposit());
            chargeRepo.save(b.getRentalCharge());
        }
    }

    public List<BookingResponse> searchAdminBookings(BookingStatus status, String q) {
        return bookingRepo.search(status, q).stream().map(this::toResponse).collect(Collectors.toList());
    }

    public BookingResponse getAdminBooking(Long id) {
        return toResponse(findEntity(id));
    }

    @Transactional
    public BookingResponse adminUpdateBooking(Long id, UpdateBookingRequest req) {
        Booking b = findEntity(id);
        if (b.getStatus() == BookingStatus.COMPLETED || b.getStatus() == BookingStatus.CANCELLED) {
            throw new BadRequestException("Cannot edit completed or cancelled bookings.");
        }
        LocalDateTime newPickup = req.getPickupDatetime() != null ? req.getPickupDatetime() : b.getPickupDatetime();
        LocalDateTime newReturn = req.getReturnDatetime() != null ? req.getReturnDatetime() : b.getReturnDatetime();
        RentalMode newMode = req.getRentalMode() != null ? req.getRentalMode() : b.getRentalMode();
        validateDateRange(newPickup, newReturn, false);

        long overlaps = bookingRepo.countOverlappingBookings(b.getVehicle().getId(), newPickup, newReturn, b.getId());
        if (overlaps > 0) {
            throw new ConflictException("Updated dates overlap with another booking for this vehicle.");
        }

        b.setPickupDatetime(newPickup);
        b.setReturnDatetime(newReturn);
        b.setRentalMode(newMode);
        if (req.getPickupLocation() != null && !req.getPickupLocation().isBlank()) {
            b.setPickupLocation(req.getPickupLocation().trim());
        }
        if (req.getDropoffLocation() != null && !req.getDropoffLocation().isBlank()) {
            b.setDropoffLocation(req.getDropoffLocation().trim());
        }
        if (req.getNotes() != null) {
            b.setNotes(req.getNotes());
        }
        bookingRepo.save(b);

        // Recalculate charges preserving existing coupon and any recorded fees
        recalculateChargeForBooking(b);
        return toResponse(b);
    }

    @Transactional
    public BookingResponse confirmBooking(Long id) {
        Booking b = findEntity(id);
        if (b.getStatus() != BookingStatus.PENDING) {
            throw new BadRequestException("Only PENDING bookings can be confirmed.");
        }
        if (b.getVehicle().getStatus() == VehicleStatus.MAINTENANCE) {
            throw new ConflictException("Vehicle is currently under maintenance.");
        }
        long overlaps = bookingRepo.countOverlappingBookings(
                b.getVehicle().getId(), b.getPickupDatetime(), b.getReturnDatetime(), b.getId());
        if (overlaps > 0) {
            throw new ConflictException("Cannot confirm: dates overlap with another booking.");
        }
        b.setStatus(BookingStatus.CONFIRMED);
        bookingRepo.save(b);
        syncVehicleStatus(b.getVehicle());
        notificationService.notifyCustomer(
                b.getCustomer().getId(),
                "Booking Confirmed: " + b.getBookingCode(),
                "Your booking for " + b.getVehicle().getName() + " has been confirmed. Please carry your valid driving licence at pickup.",
                "BOOKING_CONFIRMED",
                b.getBookingCode()
        );
        return toResponse(b);
    }

    @Transactional
    public BookingResponse rejectBooking(Long id, String reason) {
        Booking b = findEntity(id);
        if (b.getStatus() != BookingStatus.PENDING) {
            throw new BadRequestException("Only PENDING bookings can be rejected.");
        }
        b.setStatus(BookingStatus.CANCELLED);
        b.setRejectionReason(reason == null || reason.isBlank() ? "Rejected by administrator" : reason.trim());
        bookingRepo.save(b);
        syncVehicleStatus(b.getVehicle());
        return toResponse(b);
    }

    @Transactional
    public BookingResponse activateBooking(Long id) {
        Booking b = findEntity(id);
        if (b.getStatus() != BookingStatus.CONFIRMED) {
            throw new BadRequestException("Only CONFIRMED bookings can be marked as ACTIVE (picked up).");
        }
        b.setStatus(BookingStatus.ACTIVE);
        bookingRepo.save(b);
        syncVehicleStatus(b.getVehicle());
        return toResponse(b);
    }

    @Transactional
    public BookingResponse adminCancelBooking(Long id, String reason) {
        Booking b = findEntity(id);
        if (b.getStatus() == BookingStatus.COMPLETED || b.getStatus() == BookingStatus.CANCELLED) {
            throw new BadRequestException("Booking is already " + b.getStatus() + ".");
        }
        b.setStatus(BookingStatus.CANCELLED);
        b.setRejectionReason(reason == null || reason.isBlank() ? "Cancelled by administrator" : reason.trim());
        bookingRepo.save(b);
        syncVehicleStatus(b.getVehicle());
        return toResponse(b);
    }

    @Transactional
    public BookingResponse processReturn(Long bookingId, Long adminId, ReturnVehicleRequest req) {
        Booking b = findEntity(bookingId);
        if (b.getStatus() != BookingStatus.ACTIVE && b.getStatus() != BookingStatus.CONFIRMED) {
            throw new BadRequestException("Only ACTIVE or CONFIRMED bookings can be returned.");
        }
        if (returnRepo.existsByBookingId(bookingId)) {
            throw new ConflictException("Vehicle return has already been recorded for this booking.");
        }
        Admin admin = adminRepo.findById(adminId).orElse(null);

        LocalDateTime returnedAt = req.getReturnedAt() != null ? req.getReturnedAt() : LocalDateTime.now();
        long lateMinutes = Duration.between(b.getReturnDatetime(), returnedAt).toMinutes();
        int lateHours = 0;
        BigDecimal lateFee = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        if (lateMinutes > gracePeriodMinutes) {
            lateHours = (int) Math.ceil(lateMinutes / 60.0);
            lateFee = b.getVehicle().getHourlyPrice()
                    .multiply(lateFeeMultiplier)
                    .multiply(BigDecimal.valueOf(lateHours))
                    .setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal damageFee = (req.getDamageFee() == null ? BigDecimal.ZERO : req.getDamageFee())
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal deductible = (req.getInsuranceDeductible() == null ? BigDecimal.ZERO : req.getInsuranceDeductible())
                .setScale(2, RoundingMode.HALF_UP);
        if (Boolean.TRUE.equals(req.getInsuranceCovered()) && deductible.compareTo(BigDecimal.ZERO) > 0
                && damageFee.compareTo(deductible) > 0) {
            damageFee = deductible;
        }

        // Compare against PICKUP inspection for fuel, EV battery & excess km
        CategoryPolicy policy = policyRepo.findByCategoryId(b.getVehicle().getCategory().getId()).orElse(null);
        Optional<VehicleInspection> pickupInsp = inspectionRepo
                .findFirstByBookingIdAndInspectionTypeOrderByInspectedAtDesc(bookingId, "PICKUP");
        BigDecimal fuelCharge = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        int extraKm = 0;
        BigDecimal excessKmCharge = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        if (pickupInsp.isPresent() && policy != null) {
            VehicleInspection pi = pickupInsp.get();
            // Fuel / EV battery difference
            boolean isEv = "Electric".equalsIgnoreCase(b.getVehicle().getFuelType());
            if (isEv && pi.getBatteryPercent() != null && req.getBatteryPercent() != null
                    && req.getBatteryPercent() < pi.getBatteryPercent()) {
                int missingPct = pi.getBatteryPercent() - req.getBatteryPercent();
                fuelCharge = policy.getEvChargePenaltyPerPct()
                        .multiply(BigDecimal.valueOf(missingPct)).setScale(2, RoundingMode.HALF_UP);
            } else if (!isEv && pi.getFuelLevel() != null && req.getFuelLevel() != null) {
                int dropSteps = Math.max(0, fuelStep(pi.getFuelLevel()) - fuelStep(req.getFuelLevel()));
                if (dropSteps > 0) {
                    fuelCharge = policy.getRefuelChargePerStep()
                            .multiply(BigDecimal.valueOf(dropSteps)).setScale(2, RoundingMode.HALF_UP);
                }
            }
            // Excess mileage calculation
            if (!b.isUnlimitedMileage() && pi.getOdometerReading() != null && req.getOdometerReading() != null
                    && req.getOdometerReading() > pi.getOdometerReading() && policy.getDailyKmLimit() > 0) {
                int driven = req.getOdometerReading() - pi.getOdometerReading();
                long rentalDays = Math.max(1, (long) Math.ceil(Duration.between(b.getPickupDatetime(), returnedAt).toMinutes() / (60.0 * 24.0)));
                int allowed = (int) (policy.getDailyKmLimit() * rentalDays);
                if (driven > allowed) {
                    extraKm = driven - allowed;
                    excessKmCharge = policy.getExtraKmRate()
                            .multiply(BigDecimal.valueOf(extraKm)).setScale(2, RoundingMode.HALF_UP);
                }
            }
        }

        VehicleReturn vr = new VehicleReturn();
        vr.setBooking(b);
        vr.setReturnedAt(returnedAt);
        vr.setConditionStatus(req.getConditionStatus());
        vr.setFuelLevel(req.getFuelLevel());
        vr.setBatteryPercent(req.getBatteryPercent());
        vr.setOdometerReading(req.getOdometerReading());
        vr.setLateHours(lateHours);
        vr.setLateFee(lateFee);
        vr.setFuelCharge(fuelCharge);
        vr.setExcessKm(extraKm);
        vr.setExcessKmCharge(excessKmCharge);
        vr.setDamageFee(damageFee);
        vr.setInsuranceDeductible(deductible);
        vr.setDamageNotes(req.getDamageNotes());
        vr.setProcessedByAdmin(admin);
        returnRepo.save(vr);

        b.setActualReturnDatetime(returnedAt);
        b.setStatus(BookingStatus.COMPLETED);
        b.setVehicleReturn(vr);
        bookingRepo.save(b);

        RentalCharge charge = chargeRepo.findByBookingId(b.getId()).orElseThrow();
        charge.setLateFee(lateFee);
        charge.setDamageFee(damageFee);
        charge.setFuelCharge(fuelCharge);
        charge.setExtraKm(extraKm);
        charge.setExcessKmCharge(excessKmCharge);
        BigDecimal addon = charge.getUnlimitedMileageFee() != null ? charge.getUnlimitedMileageFee() : BigDecimal.ZERO;
        BigDecimal taxable = charge.getBaseAmount().add(addon).subtract(charge.getDiscountAmount()).max(BigDecimal.ZERO)
                .add(lateFee).add(damageFee).add(fuelCharge).add(excessKmCharge);
        BigDecimal newTax = taxable.multiply(taxRate).setScale(2, RoundingMode.HALF_UP);
        charge.setTaxAmount(newTax);
        charge.setTotalAmount(taxable.add(newTax).setScale(2, RoundingMode.HALF_UP));
        chargeRepo.save(charge);
        b.setRentalCharge(charge);

        Vehicle vehicle = b.getVehicle();
        if (req.getConditionStatus() == ConditionStatus.MAJOR_DAMAGE) {
            vehicle.setStatus(VehicleStatus.MAINTENANCE);
            vehicleRepo.save(vehicle);
        } else {
            syncVehicleStatus(vehicle);
        }
        notificationService.notifyCustomer(
                b.getCustomer().getId(),
                "Trip Completed: " + b.getBookingCode(),
                "Thank you for returning " + vehicle.getName() + "! Final total: ₹" + charge.getTotalAmount() + ". Please leave a quick rating & feedback in My Bookings.",
                "RETURN",
                b.getBookingCode()
        );

        return toResponse(b);
    }

    public Booking findEntity(Long id) {
        return bookingRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with ID: " + id));
    }

    public void syncVehicleStatus(Vehicle vehicle) {
        long activeMaint = maintenanceRepo.countInProgressByVehicleId(vehicle.getId());
        if (activeMaint > 0) {
            vehicle.setStatus(VehicleStatus.MAINTENANCE);
        } else {
            long activeBookings = bookingRepo.countActiveOrConfirmedByVehicle(vehicle.getId());
            vehicle.setStatus(activeBookings > 0 ? VehicleStatus.BOOKED : VehicleStatus.AVAILABLE);
        }
        vehicleRepo.save(vehicle);
    }

    private void recalculateChargeForBooking(Booking b) {
        RentalCharge charge = chargeRepo.findByBookingId(b.getId()).orElse(new RentalCharge());
        long totalMinutes = Duration.between(b.getPickupDatetime(), b.getReturnDatetime()).toMinutes();
        int units;
        String billingUnit;
        BigDecimal unitRate;
        if (b.getRentalMode() == RentalMode.HOURLY) {
            units = (int) Math.max(1, Math.ceil(totalMinutes / 60.0));
            billingUnit = "HOURS";
            unitRate = b.getVehicle().getHourlyPrice();
        } else {
            units = (int) Math.max(1, Math.ceil(totalMinutes / (60.0 * 24.0)));
            billingUnit = "DAYS";
            unitRate = b.getVehicle().getDailyPrice();
        }
        BigDecimal baseAmount = unitRate.multiply(BigDecimal.valueOf(units)).setScale(2, RoundingMode.HALF_UP);
        BigDecimal discount = b.getCoupon() != null
                ? couponService.calculateDiscount(b.getCoupon(), baseAmount)
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        BigDecimal lateFee = charge.getLateFee() != null ? charge.getLateFee() : BigDecimal.ZERO;
        BigDecimal damageFee = charge.getDamageFee() != null ? charge.getDamageFee() : BigDecimal.ZERO;
        BigDecimal taxable = baseAmount.subtract(discount).max(BigDecimal.ZERO).add(lateFee).add(damageFee);
        BigDecimal tax = taxable.multiply(taxRate).setScale(2, RoundingMode.HALF_UP);

        charge.setBooking(b);
        charge.setBillingUnit(billingUnit);
        charge.setUnitsBilled(units);
        charge.setUnitRate(unitRate);
        charge.setBaseAmount(baseAmount);
        charge.setDiscountAmount(discount);
        charge.setLateFee(lateFee);
        charge.setDamageFee(damageFee);
        charge.setTaxAmount(tax);
        charge.setTotalAmount(taxable.add(tax).setScale(2, RoundingMode.HALF_UP));
        chargeRepo.save(charge);
        b.setRentalCharge(charge);
    }

    private void validateDateRange(LocalDateTime pickupDt, LocalDateTime returnDt, boolean rejectPast) {
        if (pickupDt == null || returnDt == null) {
            throw new BadRequestException("Pickup and return date/time are required.");
        }
        if (!returnDt.isAfter(pickupDt)) {
            throw new BadRequestException("Return date/time must be after pickup date/time.");
        }
        if (rejectPast && pickupDt.isBefore(LocalDateTime.now().minusMinutes(15))) {
            throw new BadRequestException("Pickup date/time cannot be in the past.");
        }
    }

    private int fuelStep(String level) {
        if (level == null) return 4;
        String s = level.trim().toUpperCase();
        if (s.contains("FULL") || s.equals("100")) return 4;
        if (s.contains("3/4") || s.equals("75")) return 3;
        if (s.contains("1/2") || s.equals("50")) return 2;
        if (s.contains("1/4") || s.equals("25")) return 1;
        return 0;
    }

    private String generateBookingCode() {
        String datePart = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        String rand = UUID.randomUUID().toString().replace("-", "").substring(0, 5).toUpperCase();
        return "BK-" + datePart + "-" + rand;
    }

    public BookingResponse toResponse(Booking b) {
        BookingResponse r = new BookingResponse();
        r.setId(b.getId());
        r.setBookingCode(b.getBookingCode());
        r.setCustomerId(b.getCustomer().getId());
        r.setCustomerName(b.getCustomer().getFullName());
        r.setCustomerEmail(b.getCustomer().getEmail());
        r.setVehicleId(b.getVehicle().getId());
        r.setVehicleName(b.getVehicle().getName());
        r.setVehicleRegNo(b.getVehicle().getRegistrationNumber());
        r.setVehicleImageUrl(b.getVehicle().getImageUrl());
        r.setCouponCode(b.getCoupon() != null ? b.getCoupon().getCode() : null);
        r.setPickupDatetime(b.getPickupDatetime());
        r.setReturnDatetime(b.getReturnDatetime());
        r.setActualReturnDatetime(b.getActualReturnDatetime());
        r.setPickupLocation(b.getPickupLocation());
        r.setDropoffLocation(b.getDropoffLocation());
        r.setRentalMode(b.getRentalMode());
        r.setStatus(b.getStatus());
        r.setNotes(b.getNotes());
        r.setRejectionReason(b.getRejectionReason());
        r.setTermsAccepted(b.isTermsAccepted());
        r.setUnlimitedMileage(b.isUnlimitedMileage());
        r.setCancellationFee(b.getCancellationFee());
        r.setRefundAmount(b.getRefundAmount());
        r.setRefundStatus(b.getRefundStatus());
        r.setCancelledAt(b.getCancelledAt());
        r.setCreatedAt(b.getCreatedAt());

        RentalCharge c = b.getRentalCharge();
        if (c != null) {
            r.setBillingUnit(c.getBillingUnit());
            r.setUnitsBilled(c.getUnitsBilled());
            r.setUnitRate(c.getUnitRate());
            r.setBaseAmount(c.getBaseAmount());
            r.setDiscountAmount(c.getDiscountAmount());
            r.setLateFee(c.getLateFee());
            r.setDamageFee(c.getDamageFee());
            r.setFuelCharge(c.getFuelCharge());
            r.setExtraKm(c.getExtraKm());
            r.setExcessKmCharge(c.getExcessKmCharge());
            r.setUnlimitedMileageFee(c.getUnlimitedMileageFee());
            r.setSecurityDeposit(c.getSecurityDeposit());
            r.setDepositStatus(c.getDepositStatus());
            r.setDepositRefundedAmount(c.getDepositRefundedAmount());
            r.setTaxAmount(c.getTaxAmount());
            r.setTotalAmount(c.getTotalAmount());
        } else {
            r.setTotalAmount(BigDecimal.ZERO);
        }

        BigDecimal paid = paymentRepo.sumPaidByBookingId(b.getId());
        paid = paid == null ? BigDecimal.ZERO : paid.setScale(2, RoundingMode.HALF_UP);
        r.setPaidAmount(paid);
        BigDecimal total = r.getTotalAmount() == null ? BigDecimal.ZERO : r.getTotalAmount();
        r.setBalanceDue(total.subtract(paid).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP));

        returnRepo.findByBookingId(b.getId()).ifPresent(vr -> r.setReturnCondition(vr.getConditionStatus().name()));
        return r;
    }
}
