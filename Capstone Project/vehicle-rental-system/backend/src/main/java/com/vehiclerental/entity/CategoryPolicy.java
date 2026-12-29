package com.vehiclerental.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "category_policies")
public class CategoryPolicy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "category_id", nullable = false, unique = true)
    private VehicleCategory category;

    @Column(name = "security_deposit", nullable = false, precision = 10, scale = 2)
    private BigDecimal securityDeposit = BigDecimal.valueOf(1000);

    @Column(name = "daily_km_limit", nullable = false)
    private Integer dailyKmLimit = 200;

    @Column(name = "unlimited_mileage_available", nullable = false)
    private boolean unlimitedMileageAvailable = true;

    @Column(name = "unlimited_mileage_daily_fee", nullable = false, precision = 10, scale = 2)
    private BigDecimal unlimitedMileageDailyFee = BigDecimal.valueOf(299);

    @Column(name = "extra_km_rate", nullable = false, precision = 10, scale = 2)
    private BigDecimal extraKmRate = BigDecimal.valueOf(8);

    @Column(name = "refuel_charge_per_step", nullable = false, precision = 10, scale = 2)
    private BigDecimal refuelChargePerStep = BigDecimal.valueOf(250);

    @Column(name = "ev_charge_penalty_per_pct", nullable = false, precision = 10, scale = 2)
    private BigDecimal evChargePenaltyPerPct = BigDecimal.valueOf(5);

    @Column(name = "late_fee_per_hour", nullable = false, precision = 10, scale = 2)
    private BigDecimal lateFeePerHour = BigDecimal.valueOf(150);

    @Column(name = "free_cancel_hours_before", nullable = false)
    private Integer freeCancelHoursBefore = 24;

    @Column(name = "cancel_penalty_percent", nullable = false, precision = 5, scale = 2)
    private BigDecimal cancelPenaltyPercent = BigDecimal.valueOf(20);

    @Column(name = "min_driver_age", nullable = false)
    private Integer minDriverAge = 21;

    @Column(name = "safety_rules", nullable = false, length = 300)
    private String safetyRules = "Valid driving licence mandatory.";

    @Column(name = "fuel_policy_text", nullable = false, length = 400)
    private String fuelPolicyText = "Return with same fuel level.";

    @Column(name = "damage_policy_text", nullable = false, length = 400)
    private String damagePolicyText = "Report damages immediately.";

    @Column(name = "cancellation_policy_text", nullable = false, length = 400)
    private String cancellationPolicyText = "Free cancellation within policy window.";

    @Column(name = "driving_rules_text", nullable = false, length = 400)
    private String drivingRulesText = "Authorized drivers only.";

    @Column(name = "breakdown_policy_text", nullable = false, length = 400)
    private String breakdownPolicyText = "No charge for normal mechanical failures.";

    @Column(name = "insurance_terms", nullable = false, length = 400)
    private String insuranceTerms = "Third-party insurance included.";

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    @PreUpdate
    protected void touch() { this.updatedAt = LocalDateTime.now(); }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public VehicleCategory getCategory() { return category; }
    public void setCategory(VehicleCategory category) { this.category = category; }
    public BigDecimal getSecurityDeposit() { return securityDeposit; }
    public void setSecurityDeposit(BigDecimal securityDeposit) { this.securityDeposit = securityDeposit; }
    public Integer getDailyKmLimit() { return dailyKmLimit; }
    public void setDailyKmLimit(Integer dailyKmLimit) { this.dailyKmLimit = dailyKmLimit; }
    public boolean isUnlimitedMileageAvailable() { return unlimitedMileageAvailable; }
    public void setUnlimitedMileageAvailable(boolean unlimitedMileageAvailable) { this.unlimitedMileageAvailable = unlimitedMileageAvailable; }
    public BigDecimal getUnlimitedMileageDailyFee() { return unlimitedMileageDailyFee; }
    public void setUnlimitedMileageDailyFee(BigDecimal unlimitedMileageDailyFee) { this.unlimitedMileageDailyFee = unlimitedMileageDailyFee; }
    public BigDecimal getExtraKmRate() { return extraKmRate; }
    public void setExtraKmRate(BigDecimal extraKmRate) { this.extraKmRate = extraKmRate; }
    public BigDecimal getRefuelChargePerStep() { return refuelChargePerStep; }
    public void setRefuelChargePerStep(BigDecimal refuelChargePerStep) { this.refuelChargePerStep = refuelChargePerStep; }
    public BigDecimal getEvChargePenaltyPerPct() { return evChargePenaltyPerPct; }
    public void setEvChargePenaltyPerPct(BigDecimal evChargePenaltyPerPct) { this.evChargePenaltyPerPct = evChargePenaltyPerPct; }
    public BigDecimal getLateFeePerHour() { return lateFeePerHour; }
    public void setLateFeePerHour(BigDecimal lateFeePerHour) { this.lateFeePerHour = lateFeePerHour; }
    public Integer getFreeCancelHoursBefore() { return freeCancelHoursBefore; }
    public void setFreeCancelHoursBefore(Integer freeCancelHoursBefore) { this.freeCancelHoursBefore = freeCancelHoursBefore; }
    public BigDecimal getCancelPenaltyPercent() { return cancelPenaltyPercent; }
    public void setCancelPenaltyPercent(BigDecimal cancelPenaltyPercent) { this.cancelPenaltyPercent = cancelPenaltyPercent; }
    public Integer getMinDriverAge() { return minDriverAge; }
    public void setMinDriverAge(Integer minDriverAge) { this.minDriverAge = minDriverAge; }
    public String getSafetyRules() { return safetyRules; }
    public void setSafetyRules(String safetyRules) { this.safetyRules = safetyRules; }
    public String getFuelPolicyText() { return fuelPolicyText; }
    public void setFuelPolicyText(String fuelPolicyText) { this.fuelPolicyText = fuelPolicyText; }
    public String getDamagePolicyText() { return damagePolicyText; }
    public void setDamagePolicyText(String damagePolicyText) { this.damagePolicyText = damagePolicyText; }
    public String getCancellationPolicyText() { return cancellationPolicyText; }
    public void setCancellationPolicyText(String cancellationPolicyText) { this.cancellationPolicyText = cancellationPolicyText; }
    public String getDrivingRulesText() { return drivingRulesText; }
    public void setDrivingRulesText(String drivingRulesText) { this.drivingRulesText = drivingRulesText; }
    public String getBreakdownPolicyText() { return breakdownPolicyText; }
    public void setBreakdownPolicyText(String breakdownPolicyText) { this.breakdownPolicyText = breakdownPolicyText; }
    public String getInsuranceTerms() { return insuranceTerms; }
    public void setInsuranceTerms(String insuranceTerms) { this.insuranceTerms = insuranceTerms; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
