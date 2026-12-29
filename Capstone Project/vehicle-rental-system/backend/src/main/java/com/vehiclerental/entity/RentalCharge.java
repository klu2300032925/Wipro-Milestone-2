package com.vehiclerental.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "rental_charges")
public class RentalCharge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false, unique = true)
    private Booking booking;

    @Column(name = "billing_unit", nullable = false, length = 20)
    private String billingUnit;

    @Column(name = "units_billed", nullable = false)
    private Integer unitsBilled;

    @Column(name = "unit_rate", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitRate;

    @Column(name = "base_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal baseAmount;

    @Column(name = "discount_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @Column(name = "late_fee", nullable = false, precision = 10, scale = 2)
    private BigDecimal lateFee = BigDecimal.ZERO;

    @Column(name = "damage_fee", nullable = false, precision = 10, scale = 2)
    private BigDecimal damageFee = BigDecimal.ZERO;

    @Column(name = "fuel_charge", nullable = false, precision = 10, scale = 2)
    private BigDecimal fuelCharge = BigDecimal.ZERO;

    @Column(name = "extra_km", nullable = false)
    private Integer extraKm = 0;

    @Column(name = "excess_km_charge", nullable = false, precision = 10, scale = 2)
    private BigDecimal excessKmCharge = BigDecimal.ZERO;

    @Column(name = "unlimited_mileage_fee", nullable = false, precision = 10, scale = 2)
    private BigDecimal unlimitedMileageFee = BigDecimal.ZERO;

    @Column(name = "driver_fee", nullable = false, precision = 10, scale = 2)
    private BigDecimal driverFee = BigDecimal.ZERO;

    @Column(name = "fuel_plan_fee", nullable = false, precision = 10, scale = 2)
    private BigDecimal fuelPlanFee = BigDecimal.ZERO;

    @Column(name = "doorstep_fee", nullable = false, precision = 10, scale = 2)
    private BigDecimal doorstepFee = BigDecimal.ZERO;

    @Column(name = "protection_fee", nullable = false, precision = 10, scale = 2)
    private BigDecimal protectionFee = BigDecimal.ZERO;

    @Column(name = "security_deposit", nullable = false, precision = 10, scale = 2)
    private BigDecimal securityDeposit = BigDecimal.ZERO;

    @Column(name = "deposit_status", nullable = false, length = 25)
    private String depositStatus = "NOT_COLLECTED";

    @Column(name = "deposit_refunded_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal depositRefundedAmount = BigDecimal.ZERO;

    @Column(name = "tax_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal taxAmount = BigDecimal.ZERO;

    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "calculated_at", nullable = false, updatable = false)
    private LocalDateTime calculatedAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.calculatedAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Booking getBooking() { return booking; }
    public void setBooking(Booking booking) { this.booking = booking; }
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
    public BigDecimal getFuelCharge() { return fuelCharge; }
    public void setFuelCharge(BigDecimal fuelCharge) { this.fuelCharge = fuelCharge; }
    public Integer getExtraKm() { return extraKm; }
    public void setExtraKm(Integer extraKm) { this.extraKm = extraKm; }
    public BigDecimal getExcessKmCharge() { return excessKmCharge; }
    public void setExcessKmCharge(BigDecimal excessKmCharge) { this.excessKmCharge = excessKmCharge; }
    public BigDecimal getUnlimitedMileageFee() { return unlimitedMileageFee; }
    public void setUnlimitedMileageFee(BigDecimal unlimitedMileageFee) { this.unlimitedMileageFee = unlimitedMileageFee; }
    public BigDecimal getDriverFee() { return driverFee; }
    public void setDriverFee(BigDecimal driverFee) { this.driverFee = driverFee; }
    public BigDecimal getFuelPlanFee() { return fuelPlanFee; }
    public void setFuelPlanFee(BigDecimal fuelPlanFee) { this.fuelPlanFee = fuelPlanFee; }
    public BigDecimal getDoorstepFee() { return doorstepFee; }
    public void setDoorstepFee(BigDecimal doorstepFee) { this.doorstepFee = doorstepFee; }
    public BigDecimal getProtectionFee() { return protectionFee; }
    public void setProtectionFee(BigDecimal protectionFee) { this.protectionFee = protectionFee; }
    public BigDecimal getSecurityDeposit() { return securityDeposit; }
    public void setSecurityDeposit(BigDecimal securityDeposit) { this.securityDeposit = securityDeposit; }
    public String getDepositStatus() { return depositStatus; }
    public void setDepositStatus(String depositStatus) { this.depositStatus = depositStatus; }
    public BigDecimal getDepositRefundedAmount() { return depositRefundedAmount; }
    public void setDepositRefundedAmount(BigDecimal depositRefundedAmount) { this.depositRefundedAmount = depositRefundedAmount; }
    public BigDecimal getTaxAmount() { return taxAmount; }
    public void setTaxAmount(BigDecimal taxAmount) { this.taxAmount = taxAmount; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public LocalDateTime getCalculatedAt() { return calculatedAt; }
    public void setCalculatedAt(LocalDateTime calculatedAt) { this.calculatedAt = calculatedAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
