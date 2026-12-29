package com.vehiclerental.service;

import com.vehiclerental.entity.*;
import com.vehiclerental.entity.enums.BookingStatus;
import com.vehiclerental.exception.BadRequestException;
import com.vehiclerental.exception.ConflictException;
import com.vehiclerental.exception.ResourceNotFoundException;
import com.vehiclerental.exception.UnauthorizedException;
import com.vehiclerental.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PolicyOperationsService {

    private final CategoryPolicyRepository policyRepo;
    private final VehicleCategoryRepository categoryRepo;
    private final VehicleInspectionRepository inspectionRepo;
    private final IncidentReportRepository incidentRepo;
    private final BookingExtensionRepository extensionRepo;
    private final BookingRepository bookingRepo;
    private final RentalChargeRepository chargeRepo;
    private final PaymentRepository paymentRepo;
    private final AdminRepository adminRepo;
    private final CustomerRepository customerRepo;
    private final VehicleReturnRepository returnRepo;
    private final FileStorageService fileStorageService;

    @Value("${app.rental.tax-rate:0.10}")
    private BigDecimal taxRate;

    public PolicyOperationsService(CategoryPolicyRepository policyRepo,
                                   VehicleCategoryRepository categoryRepo,
                                   VehicleInspectionRepository inspectionRepo,
                                   IncidentReportRepository incidentRepo,
                                   BookingExtensionRepository extensionRepo,
                                   BookingRepository bookingRepo,
                                   RentalChargeRepository chargeRepo,
                                   PaymentRepository paymentRepo,
                                   AdminRepository adminRepo,
                                   CustomerRepository customerRepo,
                                   VehicleReturnRepository returnRepo,
                                   FileStorageService fileStorageService) {
        this.policyRepo = policyRepo;
        this.categoryRepo = categoryRepo;
        this.inspectionRepo = inspectionRepo;
        this.incidentRepo = incidentRepo;
        this.extensionRepo = extensionRepo;
        this.bookingRepo = bookingRepo;
        this.chargeRepo = chargeRepo;
        this.paymentRepo = paymentRepo;
        this.adminRepo = adminRepo;
        this.customerRepo = customerRepo;
        this.returnRepo = returnRepo;
        this.fileStorageService = fileStorageService;
    }

    // ==================== CATEGORY POLICIES ====================
    public List<Map<String, Object>> getAllPolicies() {
        return policyRepo.findAll().stream()
                .filter(p -> p.getCategory().isActive())
                .sorted(Comparator.comparing(p -> p.getCategory().getName()))
                .map(this::policyToMap)
                .collect(Collectors.toList());
    }

    public Map<String, Object> getPolicyByCategory(Long categoryId) {
        CategoryPolicy p = policyRepo.findByCategoryId(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Policy not found for category ID: " + categoryId));
        return policyToMap(p);
    }

    @Transactional
    public Map<String, Object> updatePolicy(Long id, Map<String, Object> body) {
        CategoryPolicy p = policyRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Policy not found."));
        if (body.containsKey("securityDeposit")) p.setSecurityDeposit(dec(body.get("securityDeposit")));
        if (body.containsKey("dailyKmLimit")) p.setDailyKmLimit(intVal(body.get("dailyKmLimit")));
        if (body.containsKey("unlimitedMileageAvailable")) p.setUnlimitedMileageAvailable(Boolean.TRUE.equals(body.get("unlimitedMileageAvailable")));
        if (body.containsKey("unlimitedMileageDailyFee")) p.setUnlimitedMileageDailyFee(dec(body.get("unlimitedMileageDailyFee")));
        if (body.containsKey("extraKmRate")) p.setExtraKmRate(dec(body.get("extraKmRate")));
        if (body.containsKey("refuelChargePerStep")) p.setRefuelChargePerStep(dec(body.get("refuelChargePerStep")));
        if (body.containsKey("evChargePenaltyPerPct")) p.setEvChargePenaltyPerPct(dec(body.get("evChargePenaltyPerPct")));
        if (body.containsKey("lateFeePerHour")) p.setLateFeePerHour(dec(body.get("lateFeePerHour")));
        if (body.containsKey("freeCancelHoursBefore")) p.setFreeCancelHoursBefore(intVal(body.get("freeCancelHoursBefore")));
        if (body.containsKey("cancelPenaltyPercent")) p.setCancelPenaltyPercent(dec(body.get("cancelPenaltyPercent")));
        if (body.containsKey("minDriverAge")) p.setMinDriverAge(intVal(body.get("minDriverAge")));
        if (body.containsKey("safetyRules")) p.setSafetyRules(str(body.get("safetyRules")));
        if (body.containsKey("fuelPolicyText")) p.setFuelPolicyText(str(body.get("fuelPolicyText")));
        if (body.containsKey("damagePolicyText")) p.setDamagePolicyText(str(body.get("damagePolicyText")));
        if (body.containsKey("cancellationPolicyText")) p.setCancellationPolicyText(str(body.get("cancellationPolicyText")));
        if (body.containsKey("drivingRulesText")) p.setDrivingRulesText(str(body.get("drivingRulesText")));
        if (body.containsKey("breakdownPolicyText")) p.setBreakdownPolicyText(str(body.get("breakdownPolicyText")));
        if (body.containsKey("insuranceTerms")) p.setInsuranceTerms(str(body.get("insuranceTerms")));
        return policyToMap(policyRepo.save(p));
    }

    // ==================== PICKUP & RETURN INSPECTIONS ====================
    @Transactional
    public Map<String, Object> recordInspection(Long adminId, Long bookingId, String inspectionType,
                                                String fuelLevel, Integer batteryPercent,
                                                Integer odometerReading, String conditionStatus,
                                                String existingScratches, String damageNotes,
                                                List<MultipartFile> photos) {
        Booking b = bookingRepo.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found."));
        Admin admin = adminRepo.findById(adminId).orElse(null);

        List<String> urls = new ArrayList<>();
        if (photos != null) {
            for (MultipartFile f : photos) {
                if (f != null && !f.isEmpty()) {
                    urls.add(fileStorageService.storeVehicleImage(f));
                }
            }
        }

        VehicleInspection vi = new VehicleInspection();
        vi.setBooking(b);
        vi.setInspectionType("RETURN".equalsIgnoreCase(inspectionType) ? "RETURN" : "PICKUP");
        vi.setFuelLevel(fuelLevel);
        vi.setBatteryPercent(batteryPercent);
        vi.setOdometerReading(odometerReading);
        vi.setConditionStatus(conditionStatus == null || conditionStatus.isBlank() ? "GOOD" : conditionStatus.toUpperCase());
        vi.setExistingScratches(existingScratches);
        vi.setDamageNotes(damageNotes);
        vi.setPhotoUrls(urls.isEmpty() ? null : String.join(",", urls));
        vi.setInspectedByAdmin(admin);
        return inspectionToMap(inspectionRepo.save(vi));
    }

    public List<Map<String, Object>> getAllInspections() {
        return inspectionRepo.findAllByOrderByInspectedAtDesc().stream()
                .map(this::inspectionToMap).collect(Collectors.toList());
    }

    public List<Map<String, Object>> getBookingInspections(Long bookingId, Long requireCustomerId) {
        Booking b = bookingRepo.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found."));
        if (requireCustomerId != null && !b.getCustomer().getId().equals(requireCustomerId)) {
            throw new UnauthorizedException("Access denied.");
        }
        return inspectionRepo.findByBookingIdOrderByInspectedAtDesc(bookingId).stream()
                .map(this::inspectionToMap).collect(Collectors.toList());
    }

    // ==================== BREAKDOWN, ACCIDENT & DAMAGE REPORTS ====================
    @Transactional
    public Map<String, Object> customerReportIncident(Long customerId, Long bookingId, String reportType,
                                                      String severity, String description, String location,
                                                      MultipartFile photo) {
        Booking b = bookingRepo.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found."));
        if (!b.getCustomer().getId().equals(customerId)) {
            throw new UnauthorizedException("You can only report incidents for your own bookings.");
        }
        Customer c = customerRepo.findById(customerId).orElseThrow();
        String photoUrl = (photo != null && !photo.isEmpty()) ? fileStorageService.storeVehicleImage(photo) : null;

        IncidentReport ir = new IncidentReport();
        ir.setBooking(b);
        ir.setCustomer(c);
        ir.setVehicle(b.getVehicle());
        ir.setReportType(reportType == null ? "BREAKDOWN" : reportType.trim().toUpperCase());
        ir.setSeverity(severity == null ? "MEDIUM" : severity.trim().toUpperCase());
        ir.setDescription(description.trim());
        ir.setLocation(location);
        ir.setPhotoUrl(photoUrl);
        ir.setCustomerFault(false); // Normal mechanical failure defaults to ₹0 customer charge
        ir.setStatus("OPEN");
        return incidentToMap(incidentRepo.save(ir));
    }

    public List<Map<String, Object>> getCustomerIncidents(Long customerId) {
        return incidentRepo.findByCustomerIdOrderByCreatedAtDesc(customerId).stream()
                .map(this::incidentToMap).collect(Collectors.toList());
    }

    public List<Map<String, Object>> getAllIncidents() {
        return incidentRepo.findAllByOrderByCreatedAtDesc().stream()
                .map(this::incidentToMap).collect(Collectors.toList());
    }

    @Transactional
    public Map<String, Object> adminUpdateIncident(Long id, Map<String, Object> body) {
        IncidentReport ir = incidentRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Incident report not found."));
        if (body.containsKey("status")) ir.setStatus(str(body.get("status")).toUpperCase());
        if (body.containsKey("customerFault")) ir.setCustomerFault(Boolean.TRUE.equals(body.get("customerFault")));
        if (body.containsKey("insuranceCovered")) ir.setInsuranceCovered(Boolean.TRUE.equals(body.get("insuranceCovered")));
        if (body.containsKey("repairEstimate")) ir.setRepairEstimate(dec(body.get("repairEstimate")));
        if (body.containsKey("insuranceDeductible")) ir.setInsuranceDeductible(dec(body.get("insuranceDeductible")));
        if (body.containsKey("adminNotes")) ir.setAdminNotes(str(body.get("adminNotes")));

        // Normal mechanical failure (not customer fault) = ₹0 customer liability!
        if (!ir.isCustomerFault()) {
            ir.setCustomerLiability(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        } else if (ir.isInsuranceCovered()) {
            ir.setCustomerLiability(ir.getRepairEstimate().min(ir.getInsuranceDeductible()).setScale(2, RoundingMode.HALF_UP));
        } else {
            ir.setCustomerLiability(ir.getRepairEstimate().setScale(2, RoundingMode.HALF_UP));
        }
        return incidentToMap(incidentRepo.save(ir));
    }

    // ==================== BOOKING EXTENSIONS ====================
    @Transactional
    public Map<String, Object> requestExtension(Long customerId, Long bookingId,
                                                LocalDateTime requestedReturn, String reason) {
        Booking b = bookingRepo.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found."));
        if (!b.getCustomer().getId().equals(customerId)) {
            throw new UnauthorizedException("You can only extend your own bookings.");
        }
        if (b.getStatus() != BookingStatus.CONFIRMED && b.getStatus() != BookingStatus.ACTIVE) {
            throw new BadRequestException("Only CONFIRMED or ACTIVE bookings can be extended.");
        }
        if (!requestedReturn.isAfter(b.getReturnDatetime())) {
            throw new BadRequestException("New return time must be after the current return time.");
        }
        long overlaps = bookingRepo.countOverlappingBookings(b.getVehicle().getId(), b.getPickupDatetime(), requestedReturn, b.getId());
        if (overlaps > 0) {
            throw new ConflictException("Extension conflicts with another booking for this vehicle.");
        }

        long extraMinutes = Duration.between(b.getReturnDatetime(), requestedReturn).toMinutes();
        BigDecimal extraCharge;
        if (extraMinutes >= 24 * 60) {
            long days = (long) Math.ceil(extraMinutes / (60.0 * 24.0));
            extraCharge = b.getVehicle().getDailyPrice().multiply(BigDecimal.valueOf(days));
        } else {
            long hours = Math.max(1, (long) Math.ceil(extraMinutes / 60.0));
            extraCharge = b.getVehicle().getHourlyPrice().multiply(BigDecimal.valueOf(hours));
        }
        extraCharge = extraCharge.multiply(BigDecimal.ONE.add(taxRate)).setScale(2, RoundingMode.HALF_UP);

        BookingExtension ext = new BookingExtension();
        ext.setBooking(b);
        ext.setCustomer(b.getCustomer());
        ext.setRequestedReturnDatetime(requestedReturn);
        ext.setExtraCharge(extraCharge);
        ext.setReason(reason);
        ext.setStatus("PENDING");
        return extensionToMap(extensionRepo.save(ext));
    }

    public List<Map<String, Object>> getCustomerExtensions(Long customerId) {
        return extensionRepo.findByCustomerIdOrderByCreatedAtDesc(customerId).stream()
                .map(this::extensionToMap).collect(Collectors.toList());
    }

    public List<Map<String, Object>> getAllExtensions() {
        return extensionRepo.findAllByOrderByCreatedAtDesc().stream()
                .map(this::extensionToMap).collect(Collectors.toList());
    }

    @Transactional
    public Map<String, Object> decideExtension(Long id, boolean approve, String adminNotes) {
        BookingExtension ext = extensionRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Extension request not found."));
        if (!"PENDING".equals(ext.getStatus())) {
            throw new BadRequestException("Extension request is already " + ext.getStatus());
        }
        ext.setAdminNotes(adminNotes);
        if (approve) {
            Booking b = ext.getBooking();
            long overlaps = bookingRepo.countOverlappingBookings(
                    b.getVehicle().getId(), b.getPickupDatetime(), ext.getRequestedReturnDatetime(), b.getId());
            if (overlaps > 0) {
                throw new ConflictException("Cannot approve: conflicts with another booking.");
            }
            b.setReturnDatetime(ext.getRequestedReturnDatetime());
            bookingRepo.save(b);

            RentalCharge rc = b.getRentalCharge();
            if (rc != null) {
                long totalMinutes = Duration.between(b.getPickupDatetime(), b.getReturnDatetime()).toMinutes();
                int units = (int) Math.max(1, Math.ceil(totalMinutes / ("HOURS".equals(rc.getBillingUnit()) ? 60.0 : 1440.0)));
                BigDecimal base = rc.getUnitRate().multiply(BigDecimal.valueOf(units)).setScale(2, RoundingMode.HALF_UP);
                BigDecimal addon = rc.getUnlimitedMileageFee() != null ? rc.getUnlimitedMileageFee() : BigDecimal.ZERO;
                BigDecimal taxable = base.add(addon).subtract(rc.getDiscountAmount()).max(BigDecimal.ZERO)
                        .add(rc.getLateFee()).add(rc.getDamageFee()).add(rc.getFuelCharge()).add(rc.getExcessKmCharge());
                BigDecimal tax = taxable.multiply(taxRate).setScale(2, RoundingMode.HALF_UP);
                rc.setUnitsBilled(units);
                rc.setBaseAmount(base);
                rc.setTaxAmount(tax);
                rc.setTotalAmount(taxable.add(tax).setScale(2, RoundingMode.HALF_UP));
                chargeRepo.save(rc);
            }
            ext.setStatus("APPROVED");
        } else {
            ext.setStatus("REJECTED");
        }
        return extensionToMap(extensionRepo.save(ext));
    }

    // ==================== SECURITY DEPOSIT & CANCELLATION REFUND ====================
    @Transactional
    public Map<String, Object> processDepositRefund(Long bookingId, String status, BigDecimal refundedAmount) {
        RentalCharge rc = chargeRepo.findByBookingId(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Rental charges not found."));
        String st = status == null ? "REFUNDED" : status.trim().toUpperCase();
        rc.setDepositStatus(st);
        if ("REFUNDED".equals(st)) {
            rc.setDepositRefundedAmount(rc.getSecurityDeposit());
        } else if ("PARTIALLY_REFUNDED".equals(st)) {
            rc.setDepositRefundedAmount(refundedAmount == null ? BigDecimal.ZERO : refundedAmount.min(rc.getSecurityDeposit()).max(BigDecimal.ZERO));
        } else {
            rc.setDepositRefundedAmount(BigDecimal.ZERO);
        }
        chargeRepo.save(rc);
        return Map.of("bookingId", bookingId, "depositStatus", rc.getDepositStatus(),
                "securityDeposit", rc.getSecurityDeposit(), "depositRefundedAmount", rc.getDepositRefundedAmount());
    }

    @Transactional
    public Map<String, Object> markCancelRefundComplete(Long bookingId) {
        Booking b = bookingRepo.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found."));
        b.setRefundStatus("REFUNDED");
        bookingRepo.save(b);
        return Map.of("bookingId", bookingId, "refundStatus", b.getRefundStatus(), "refundAmount", b.getRefundAmount());
    }

    // ==================== FULL TRANSPARENT INVOICE ====================
    public Map<String, Object> getBookingInvoice(Long bookingId, Long requireCustomerId) {
        Booking b = bookingRepo.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found."));
        if (requireCustomerId != null && !b.getCustomer().getId().equals(requireCustomerId)) {
            throw new UnauthorizedException("You can only view invoices for your own bookings.");
        }
        RentalCharge rc = b.getRentalCharge();
        CategoryPolicy policy = policyRepo.findByCategoryId(b.getVehicle().getCategory().getId()).orElse(null);
        BigDecimal paid = paymentRepo.sumPaidByBookingId(bookingId);
        if (paid == null) paid = BigDecimal.ZERO;

        Map<String, Object> inv = new LinkedHashMap<>();
        inv.put("invoiceNumber", "INV-" + b.getBookingCode());
        inv.put("bookingCode", b.getBookingCode());
        inv.put("bookingStatus", b.getStatus().name());
        inv.put("generatedAt", LocalDateTime.now());
        inv.put("customerName", b.getCustomer().getFullName());
        inv.put("customerEmail", b.getCustomer().getEmail());
        inv.put("customerPhone", b.getCustomer().getPhone());
        inv.put("drivingLicense", b.getCustomer().getDrivingLicenseNumber());
        inv.put("vehicleName", b.getVehicle().getName());
        inv.put("vehicleCategory", b.getVehicle().getCategory().getName());
        inv.put("vehicleRegNo", b.getVehicle().getRegistrationNumber());
        inv.put("fuelType", b.getVehicle().getFuelType());
        inv.put("pickupDatetime", b.getPickupDatetime());
        inv.put("returnDatetime", b.getReturnDatetime());
        inv.put("actualReturnDatetime", b.getActualReturnDatetime());
        inv.put("pickupLocation", b.getPickupLocation());
        inv.put("dropoffLocation", b.getDropoffLocation());
        inv.put("unlimitedMileage", b.isUnlimitedMileage());
        inv.put("termsAccepted", b.isTermsAccepted());
        inv.put("cancellationFee", b.getCancellationFee());
        inv.put("refundAmount", b.getRefundAmount());
        inv.put("refundStatus", b.getRefundStatus());

        if (rc != null) {
            inv.put("billingUnit", rc.getBillingUnit());
            inv.put("unitsBilled", rc.getUnitsBilled());
            inv.put("unitRate", rc.getUnitRate());
            inv.put("baseAmount", rc.getBaseAmount());
            inv.put("unlimitedMileageFee", rc.getUnlimitedMileageFee());
            inv.put("couponCode", b.getCoupon() != null ? b.getCoupon().getCode() : null);
            inv.put("discountAmount", rc.getDiscountAmount());
            inv.put("lateFee", rc.getLateFee());
            inv.put("fuelCharge", rc.getFuelCharge());
            inv.put("extraKm", rc.getExtraKm());
            inv.put("excessKmCharge", rc.getExcessKmCharge());
            inv.put("damageFee", rc.getDamageFee());
            inv.put("taxAmount", rc.getTaxAmount());
            inv.put("totalAmount", rc.getTotalAmount());
            inv.put("securityDeposit", rc.getSecurityDeposit());
            inv.put("depositStatus", rc.getDepositStatus());
            inv.put("depositRefundedAmount", rc.getDepositRefundedAmount());
            inv.put("paidAmount", paid.setScale(2, RoundingMode.HALF_UP));
            inv.put("balanceDue", rc.getTotalAmount().subtract(paid).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP));
        }

        if (policy != null) {
            inv.put("dailyKmLimit", policy.getDailyKmLimit());
            inv.put("extraKmRate", policy.getExtraKmRate());
            inv.put("fuelPolicyText", policy.getFuelPolicyText());
            inv.put("cancellationPolicyText", policy.getCancellationPolicyText());
            inv.put("insuranceTerms", policy.getInsuranceTerms());
        }

        inv.put("inspections", inspectionRepo.findByBookingIdOrderByInspectedAtDesc(bookingId).stream()
                .map(this::inspectionToMap).collect(Collectors.toList()));
        returnRepo.findByBookingId(bookingId).ifPresent(vr -> {
            Map<String, Object> rm = new LinkedHashMap<>();
            rm.put("conditionStatus", vr.getConditionStatus().name());
            rm.put("fuelLevel", vr.getFuelLevel());
            rm.put("batteryPercent", vr.getBatteryPercent());
            rm.put("odometerReading", vr.getOdometerReading());
            rm.put("lateHours", vr.getLateHours());
            rm.put("damageNotes", vr.getDamageNotes());
            inv.put("returnReport", rm);
        });
        return inv;
    }

    // ==================== MAPPERS ====================
    private Map<String, Object> policyToMap(CategoryPolicy p) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", p.getId());
        m.put("categoryId", p.getCategory().getId());
        m.put("categoryName", p.getCategory().getName());
        m.put("securityDeposit", p.getSecurityDeposit());
        m.put("dailyKmLimit", p.getDailyKmLimit());
        m.put("unlimitedMileageAvailable", p.isUnlimitedMileageAvailable());
        m.put("unlimitedMileageDailyFee", p.getUnlimitedMileageDailyFee());
        m.put("extraKmRate", p.getExtraKmRate());
        m.put("refuelChargePerStep", p.getRefuelChargePerStep());
        m.put("evChargePenaltyPerPct", p.getEvChargePenaltyPerPct());
        m.put("lateFeePerHour", p.getLateFeePerHour());
        m.put("freeCancelHoursBefore", p.getFreeCancelHoursBefore());
        m.put("cancelPenaltyPercent", p.getCancelPenaltyPercent());
        m.put("minDriverAge", p.getMinDriverAge());
        m.put("safetyRules", p.getSafetyRules());
        m.put("fuelPolicyText", p.getFuelPolicyText());
        m.put("damagePolicyText", p.getDamagePolicyText());
        m.put("cancellationPolicyText", p.getCancellationPolicyText());
        m.put("drivingRulesText", p.getDrivingRulesText());
        m.put("breakdownPolicyText", p.getBreakdownPolicyText());
        m.put("insuranceTerms", p.getInsuranceTerms());
        m.put("updatedAt", p.getUpdatedAt());
        return m;
    }

    private Map<String, Object> inspectionToMap(VehicleInspection vi) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", vi.getId());
        m.put("bookingId", vi.getBooking().getId());
        m.put("bookingCode", vi.getBooking().getBookingCode());
        m.put("vehicleName", vi.getBooking().getVehicle().getName());
        m.put("inspectionType", vi.getInspectionType());
        m.put("fuelLevel", vi.getFuelLevel());
        m.put("batteryPercent", vi.getBatteryPercent());
        m.put("odometerReading", vi.getOdometerReading());
        m.put("conditionStatus", vi.getConditionStatus());
        m.put("existingScratches", vi.getExistingScratches());
        m.put("damageNotes", vi.getDamageNotes());
        m.put("photoUrls", vi.getPhotoUrls() == null || vi.getPhotoUrls().isBlank()
                ? List.of() : Arrays.asList(vi.getPhotoUrls().split(",")));
        m.put("inspectedAt", vi.getInspectedAt());
        return m;
    }

    private Map<String, Object> incidentToMap(IncidentReport ir) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", ir.getId());
        m.put("bookingId", ir.getBooking().getId());
        m.put("bookingCode", ir.getBooking().getBookingCode());
        m.put("customerName", ir.getCustomer().getFullName());
        m.put("vehicleName", ir.getVehicle().getName());
        m.put("reportType", ir.getReportType());
        m.put("severity", ir.getSeverity());
        m.put("description", ir.getDescription());
        m.put("location", ir.getLocation());
        m.put("photoUrl", ir.getPhotoUrl());
        m.put("customerFault", ir.isCustomerFault());
        m.put("insuranceCovered", ir.isInsuranceCovered());
        m.put("repairEstimate", ir.getRepairEstimate());
        m.put("insuranceDeductible", ir.getInsuranceDeductible());
        m.put("customerLiability", ir.getCustomerLiability());
        m.put("status", ir.getStatus());
        m.put("adminNotes", ir.getAdminNotes());
        m.put("createdAt", ir.getCreatedAt());
        return m;
    }

    private Map<String, Object> extensionToMap(BookingExtension ex) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", ex.getId());
        m.put("bookingId", ex.getBooking().getId());
        m.put("bookingCode", ex.getBooking().getBookingCode());
        m.put("customerName", ex.getCustomer().getFullName());
        m.put("vehicleName", ex.getBooking().getVehicle().getName());
        m.put("currentReturnDatetime", ex.getBooking().getReturnDatetime());
        m.put("requestedReturnDatetime", ex.getRequestedReturnDatetime());
        m.put("extraCharge", ex.getExtraCharge());
        m.put("reason", ex.getReason());
        m.put("status", ex.getStatus());
        m.put("adminNotes", ex.getAdminNotes());
        m.put("createdAt", ex.getCreatedAt());
        return m;
    }

    private BigDecimal dec(Object o) { return o == null ? BigDecimal.ZERO : new BigDecimal(String.valueOf(o)).setScale(2, RoundingMode.HALF_UP); }
    private Integer intVal(Object o) { return o == null ? 0 : Integer.parseInt(String.valueOf(o)); }
    private String str(Object o) { return o == null ? "" : String.valueOf(o).trim(); }
}
