package com.vehiclerental.dto;

import com.vehiclerental.entity.enums.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class BookingDtos {

    public static class PriceCalculationResponse {
        private Long vehicleId;
        private String vehicleName;
        private RentalMode rentalMode;
        private String billingUnit;
        private int unitsBilled;
        private BigDecimal unitRate;
        private BigDecimal baseAmount;
        private String couponCode;
        private BigDecimal discountAmount;
        private BigDecimal taxRate;
        private BigDecimal taxAmount;
        private BigDecimal totalAmount;
        private BigDecimal originalTaxAmount;
        private BigDecimal originalTotalAmount;
        private BigDecimal totalSavings;
        private BigDecimal securityDeposit;
        private BigDecimal unlimitedMileageFee;
        private boolean unlimitedMileageAvailable;
        private Integer dailyKmLimit;
        private BigDecimal extraKmRate;
        private Integer minDriverAge;
        private Integer freeCancelHoursBefore;
        private BigDecimal cancelPenaltyPercent;
        private String safetyRules;
        private boolean available;
        private String availabilityMessage;

        public Long getVehicleId() { return vehicleId; }
        public void setVehicleId(Long vehicleId) { this.vehicleId = vehicleId; }
        public String getVehicleName() { return vehicleName; }
        public void setVehicleName(String vehicleName) { this.vehicleName = vehicleName; }
        public RentalMode getRentalMode() { return rentalMode; }
        public void setRentalMode(RentalMode rentalMode) { this.rentalMode = rentalMode; }
        public String getBillingUnit() { return billingUnit; }
        public void setBillingUnit(String billingUnit) { this.billingUnit = billingUnit; }
        public int getUnitsBilled() { return unitsBilled; }
        public void setUnitsBilled(int unitsBilled) { this.unitsBilled = unitsBilled; }
        public BigDecimal getUnitRate() { return unitRate; }
        public void setUnitRate(BigDecimal unitRate) { this.unitRate = unitRate; }
        public BigDecimal getBaseAmount() { return baseAmount; }
        public void setBaseAmount(BigDecimal baseAmount) { this.baseAmount = baseAmount; }
        public String getCouponCode() { return couponCode; }
        public void setCouponCode(String couponCode) { this.couponCode = couponCode; }
        public BigDecimal getDiscountAmount() { return discountAmount; }
        public void setDiscountAmount(BigDecimal discountAmount) { this.discountAmount = discountAmount; }
        public BigDecimal getTaxRate() { return taxRate; }
        public void setTaxRate(BigDecimal taxRate) { this.taxRate = taxRate; }
        public BigDecimal getTaxAmount() { return taxAmount; }
        public void setTaxAmount(BigDecimal taxAmount) { this.taxAmount = taxAmount; }
        public BigDecimal getTotalAmount() { return totalAmount; }
        public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
        public BigDecimal getOriginalTaxAmount() { return originalTaxAmount; }
        public void setOriginalTaxAmount(BigDecimal originalTaxAmount) { this.originalTaxAmount = originalTaxAmount; }
        public BigDecimal getOriginalTotalAmount() { return originalTotalAmount; }
        public void setOriginalTotalAmount(BigDecimal originalTotalAmount) { this.originalTotalAmount = originalTotalAmount; }
        public BigDecimal getTotalSavings() { return totalSavings; }
        public void setTotalSavings(BigDecimal totalSavings) { this.totalSavings = totalSavings; }
        public BigDecimal getSecurityDeposit() { return securityDeposit; }
        public void setSecurityDeposit(BigDecimal securityDeposit) { this.securityDeposit = securityDeposit; }
        public BigDecimal getUnlimitedMileageFee() { return unlimitedMileageFee; }
        public void setUnlimitedMileageFee(BigDecimal unlimitedMileageFee) { this.unlimitedMileageFee = unlimitedMileageFee; }
        public boolean isUnlimitedMileageAvailable() { return unlimitedMileageAvailable; }
        public void setUnlimitedMileageAvailable(boolean unlimitedMileageAvailable) { this.unlimitedMileageAvailable = unlimitedMileageAvailable; }
        public Integer getDailyKmLimit() { return dailyKmLimit; }
        public void setDailyKmLimit(Integer dailyKmLimit) { this.dailyKmLimit = dailyKmLimit; }
        public BigDecimal getExtraKmRate() { return extraKmRate; }
        public void setExtraKmRate(BigDecimal extraKmRate) { this.extraKmRate = extraKmRate; }
        public Integer getMinDriverAge() { return minDriverAge; }
        public void setMinDriverAge(Integer minDriverAge) { this.minDriverAge = minDriverAge; }
        public Integer getFreeCancelHoursBefore() { return freeCancelHoursBefore; }
        public void setFreeCancelHoursBefore(Integer freeCancelHoursBefore) { this.freeCancelHoursBefore = freeCancelHoursBefore; }
        public BigDecimal getCancelPenaltyPercent() { return cancelPenaltyPercent; }
        public void setCancelPenaltyPercent(BigDecimal cancelPenaltyPercent) { this.cancelPenaltyPercent = cancelPenaltyPercent; }
        public String getSafetyRules() { return safetyRules; }
        public void setSafetyRules(String safetyRules) { this.safetyRules = safetyRules; }
        public boolean isAvailable() { return available; }
        public void setAvailable(boolean available) { this.available = available; }
        public String getAvailabilityMessage() { return availabilityMessage; }
        public void setAvailabilityMessage(String availabilityMessage) { this.availabilityMessage = availabilityMessage; }
    }

    public static class CreateBookingRequest {
        @NotNull(message = "Vehicle is required")
        private Long vehicleId;
        @NotNull(message = "Pickup date and time is required")
        private LocalDateTime pickupDatetime;
        @NotNull(message = "Return date and time is required")
        private LocalDateTime returnDatetime;
        @NotBlank(message = "Pickup location is required")
        @Size(max = 200)
        private String pickupLocation;
        @NotBlank(message = "Dropoff location is required")
        @Size(max = 200)
        private String dropoffLocation;
        @NotNull(message = "Rental mode is required")
        private RentalMode rentalMode = RentalMode.DAILY;
        private String couponCode;
        private String notes;
        private Boolean unlimitedMileage = false;
        private Boolean termsAccepted = false;

        public Boolean getUnlimitedMileage() { return unlimitedMileage; }
        public void setUnlimitedMileage(Boolean unlimitedMileage) { this.unlimitedMileage = unlimitedMileage; }
        public Boolean getTermsAccepted() { return termsAccepted; }
        public void setTermsAccepted(Boolean termsAccepted) { this.termsAccepted = termsAccepted; }

        public Long getVehicleId() { return vehicleId; }
        public void setVehicleId(Long vehicleId) { this.vehicleId = vehicleId; }
        public LocalDateTime getPickupDatetime() { return pickupDatetime; }
        public void setPickupDatetime(LocalDateTime pickupDatetime) { this.pickupDatetime = pickupDatetime; }
        public LocalDateTime getReturnDatetime() { return returnDatetime; }
        public void setReturnDatetime(LocalDateTime returnDatetime) { this.returnDatetime = returnDatetime; }
        public String getPickupLocation() { return pickupLocation; }
        public void setPickupLocation(String pickupLocation) { this.pickupLocation = pickupLocation; }
        public String getDropoffLocation() { return dropoffLocation; }
        public void setDropoffLocation(String dropoffLocation) { this.dropoffLocation = dropoffLocation; }
        public RentalMode getRentalMode() { return rentalMode; }
        public void setRentalMode(RentalMode rentalMode) { this.rentalMode = rentalMode; }
        public String getCouponCode() { return couponCode; }
        public void setCouponCode(String couponCode) { this.couponCode = couponCode; }
        public String getNotes() { return notes; }
        public void setNotes(String notes) { this.notes = notes; }
    }

    public static class UpdateBookingRequest {
        private LocalDateTime pickupDatetime;
        private LocalDateTime returnDatetime;
        private String pickupLocation;
        private String dropoffLocation;
        private RentalMode rentalMode;
        private String notes;

        public LocalDateTime getPickupDatetime() { return pickupDatetime; }
        public void setPickupDatetime(LocalDateTime pickupDatetime) { this.pickupDatetime = pickupDatetime; }
        public LocalDateTime getReturnDatetime() { return returnDatetime; }
        public void setReturnDatetime(LocalDateTime returnDatetime) { this.returnDatetime = returnDatetime; }
        public String getPickupLocation() { return pickupLocation; }
        public void setPickupLocation(String pickupLocation) { this.pickupLocation = pickupLocation; }
        public String getDropoffLocation() { return dropoffLocation; }
        public void setDropoffLocation(String dropoffLocation) { this.dropoffLocation = dropoffLocation; }
        public RentalMode getRentalMode() { return rentalMode; }
        public void setRentalMode(RentalMode rentalMode) { this.rentalMode = rentalMode; }
        public String getNotes() { return notes; }
        public void setNotes(String notes) { this.notes = notes; }
    }

    public static class ReturnVehicleRequest {
        private LocalDateTime returnedAt;
        @NotNull(message = "Vehicle condition is required")
        private ConditionStatus conditionStatus = ConditionStatus.GOOD;
        private String fuelLevel;
        private Integer batteryPercent;
        private Integer odometerReading;
        @DecimalMin("0.00")
        private BigDecimal damageFee = BigDecimal.ZERO;
        @DecimalMin("0.00")
        private BigDecimal insuranceDeductible = BigDecimal.ZERO;
        private Boolean insuranceCovered = false;
        private String damageNotes;

        public Integer getBatteryPercent() { return batteryPercent; }
        public void setBatteryPercent(Integer batteryPercent) { this.batteryPercent = batteryPercent; }
        public BigDecimal getInsuranceDeductible() { return insuranceDeductible; }
        public void setInsuranceDeductible(BigDecimal insuranceDeductible) { this.insuranceDeductible = insuranceDeductible; }
        public Boolean getInsuranceCovered() { return insuranceCovered; }
        public void setInsuranceCovered(Boolean insuranceCovered) { this.insuranceCovered = insuranceCovered; }

        public LocalDateTime getReturnedAt() { return returnedAt; }
        public void setReturnedAt(LocalDateTime returnedAt) { this.returnedAt = returnedAt; }
        public ConditionStatus getConditionStatus() { return conditionStatus; }
        public void setConditionStatus(ConditionStatus conditionStatus) { this.conditionStatus = conditionStatus; }
        public String getFuelLevel() { return fuelLevel; }
        public void setFuelLevel(String fuelLevel) { this.fuelLevel = fuelLevel; }
        public Integer getOdometerReading() { return odometerReading; }
        public void setOdometerReading(Integer odometerReading) { this.odometerReading = odometerReading; }
        public BigDecimal getDamageFee() { return damageFee; }
        public void setDamageFee(BigDecimal damageFee) { this.damageFee = damageFee; }
        public String getDamageNotes() { return damageNotes; }
        public void setDamageNotes(String damageNotes) { this.damageNotes = damageNotes; }
    }

    public static class BookingResponse {
        private Long id;
        private String bookingCode;
        private Long customerId;
        private String customerName;
        private String customerEmail;
        private Long vehicleId;
        private String vehicleName;
        private String vehicleRegNo;
        private String vehicleImageUrl;
        private String couponCode;
        private LocalDateTime pickupDatetime;
        private LocalDateTime returnDatetime;
        private LocalDateTime actualReturnDatetime;
        private String pickupLocation;
        private String dropoffLocation;
        private RentalMode rentalMode;
        private BookingStatus status;
        private String notes;
        private String rejectionReason;
        private String billingUnit;
        private Integer unitsBilled;
        private BigDecimal unitRate;
        private BigDecimal baseAmount;
        private BigDecimal discountAmount;
        private BigDecimal lateFee;
        private BigDecimal damageFee;
        private BigDecimal taxAmount;
        private BigDecimal totalAmount;
        private BigDecimal paidAmount;
        private BigDecimal balanceDue;
        private String returnCondition;
        private boolean termsAccepted;
        private boolean unlimitedMileage;
        private BigDecimal unlimitedMileageFee;
        private BigDecimal securityDeposit;
        private String depositStatus;
        private BigDecimal depositRefundedAmount;
        private BigDecimal fuelCharge;
        private Integer extraKm;
        private BigDecimal excessKmCharge;
        private BigDecimal cancellationFee;
        private BigDecimal refundAmount;
        private String refundStatus;
        private LocalDateTime cancelledAt;
        private LocalDateTime createdAt;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getBookingCode() { return bookingCode; }
        public void setBookingCode(String bookingCode) { this.bookingCode = bookingCode; }
        public Long getCustomerId() { return customerId; }
        public void setCustomerId(Long customerId) { this.customerId = customerId; }
        public String getCustomerName() { return customerName; }
        public void setCustomerName(String customerName) { this.customerName = customerName; }
        public String getCustomerEmail() { return customerEmail; }
        public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }
        public Long getVehicleId() { return vehicleId; }
        public void setVehicleId(Long vehicleId) { this.vehicleId = vehicleId; }
        public String getVehicleName() { return vehicleName; }
        public void setVehicleName(String vehicleName) { this.vehicleName = vehicleName; }
        public String getVehicleRegNo() { return vehicleRegNo; }
        public void setVehicleRegNo(String vehicleRegNo) { this.vehicleRegNo = vehicleRegNo; }
        public String getVehicleImageUrl() { return vehicleImageUrl; }
        public void setVehicleImageUrl(String vehicleImageUrl) { this.vehicleImageUrl = vehicleImageUrl; }
        public String getCouponCode() { return couponCode; }
        public void setCouponCode(String couponCode) { this.couponCode = couponCode; }
        public LocalDateTime getPickupDatetime() { return pickupDatetime; }
        public void setPickupDatetime(LocalDateTime pickupDatetime) { this.pickupDatetime = pickupDatetime; }
        public LocalDateTime getReturnDatetime() { return returnDatetime; }
        public void setReturnDatetime(LocalDateTime returnDatetime) { this.returnDatetime = returnDatetime; }
        public LocalDateTime getActualReturnDatetime() { return actualReturnDatetime; }
        public void setActualReturnDatetime(LocalDateTime actualReturnDatetime) { this.actualReturnDatetime = actualReturnDatetime; }
        public String getPickupLocation() { return pickupLocation; }
        public void setPickupLocation(String pickupLocation) { this.pickupLocation = pickupLocation; }
        public String getDropoffLocation() { return dropoffLocation; }
        public void setDropoffLocation(String dropoffLocation) { this.dropoffLocation = dropoffLocation; }
        public RentalMode getRentalMode() { return rentalMode; }
        public void setRentalMode(RentalMode rentalMode) { this.rentalMode = rentalMode; }
        public BookingStatus getStatus() { return status; }
        public void setStatus(BookingStatus status) { this.status = status; }
        public String getNotes() { return notes; }
        public void setNotes(String notes) { this.notes = notes; }
        public String getRejectionReason() { return rejectionReason; }
        public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }
        public String getBillingUnit() { return billingUnit; }
        public void setBillingUnit(String billingUnit) { this.billingUnit = billingUnit; }
        public Integer getUnitsBilled() { return unitsBilled; }
        public void setUnitsBilled(Integer unitsBilled) { this.unitsBilled = unitsBilled; }
        public BigDecimal getUnitRate() { return unitRate; }
        public void setUnitRate(BigDecimal unitRate) { this.unitRate = unitRate; }
        public BigDecimal getBaseAmount() { return baseAmount; }
        public void setBaseAmount(BigDecimal baseAmount) { this.baseAmount = baseAmount; }
        public BigDecimal getDiscountAmount() { return discountAmount; }
        public void setDiscountAmount(BigDecimal discountAmount) { this.discountAmount = discountAmount; }
        public BigDecimal getLateFee() { return lateFee; }
        public void setLateFee(BigDecimal lateFee) { this.lateFee = lateFee; }
        public BigDecimal getDamageFee() { return damageFee; }
        public void setDamageFee(BigDecimal damageFee) { this.damageFee = damageFee; }
        public BigDecimal getTaxAmount() { return taxAmount; }
        public void setTaxAmount(BigDecimal taxAmount) { this.taxAmount = taxAmount; }
        public BigDecimal getTotalAmount() { return totalAmount; }
        public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
        public BigDecimal getPaidAmount() { return paidAmount; }
        public void setPaidAmount(BigDecimal paidAmount) { this.paidAmount = paidAmount; }
        public BigDecimal getBalanceDue() { return balanceDue; }
        public void setBalanceDue(BigDecimal balanceDue) { this.balanceDue = balanceDue; }
        public String getReturnCondition() { return returnCondition; }
        public void setReturnCondition(String returnCondition) { this.returnCondition = returnCondition; }
        public boolean isTermsAccepted() { return termsAccepted; }
        public void setTermsAccepted(boolean termsAccepted) { this.termsAccepted = termsAccepted; }
        public boolean isUnlimitedMileage() { return unlimitedMileage; }
        public void setUnlimitedMileage(boolean unlimitedMileage) { this.unlimitedMileage = unlimitedMileage; }
        public BigDecimal getUnlimitedMileageFee() { return unlimitedMileageFee; }
        public void setUnlimitedMileageFee(BigDecimal unlimitedMileageFee) { this.unlimitedMileageFee = unlimitedMileageFee; }
        public BigDecimal getSecurityDeposit() { return securityDeposit; }
        public void setSecurityDeposit(BigDecimal securityDeposit) { this.securityDeposit = securityDeposit; }
        public String getDepositStatus() { return depositStatus; }
        public void setDepositStatus(String depositStatus) { this.depositStatus = depositStatus; }
        public BigDecimal getDepositRefundedAmount() { return depositRefundedAmount; }
        public void setDepositRefundedAmount(BigDecimal depositRefundedAmount) { this.depositRefundedAmount = depositRefundedAmount; }
        public BigDecimal getFuelCharge() { return fuelCharge; }
        public void setFuelCharge(BigDecimal fuelCharge) { this.fuelCharge = fuelCharge; }
        public Integer getExtraKm() { return extraKm; }
        public void setExtraKm(Integer extraKm) { this.extraKm = extraKm; }
        public BigDecimal getExcessKmCharge() { return excessKmCharge; }
        public void setExcessKmCharge(BigDecimal excessKmCharge) { this.excessKmCharge = excessKmCharge; }
        public BigDecimal getCancellationFee() { return cancellationFee; }
        public void setCancellationFee(BigDecimal cancellationFee) { this.cancellationFee = cancellationFee; }
        public BigDecimal getRefundAmount() { return refundAmount; }
        public void setRefundAmount(BigDecimal refundAmount) { this.refundAmount = refundAmount; }
        public String getRefundStatus() { return refundStatus; }
        public void setRefundStatus(String refundStatus) { this.refundStatus = refundStatus; }
        public LocalDateTime getCancelledAt() { return cancelledAt; }
        public void setCancelledAt(LocalDateTime cancelledAt) { this.cancelledAt = cancelledAt; }
        public LocalDateTime getCreatedAt() { return createdAt; }
        public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    }
}
