package com.vehiclerental.entity;

import com.vehiclerental.entity.enums.ConditionStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "`returns`")
public class VehicleReturn {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false, unique = true)
    private Booking booking;

    @Column(name = "returned_at", nullable = false)
    private LocalDateTime returnedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "condition_status", nullable = false, length = 30)
    private ConditionStatus conditionStatus = ConditionStatus.GOOD;

    @Column(name = "fuel_level", length = 30)
    private String fuelLevel;

    @Column(name = "battery_percent")
    private Integer batteryPercent;

    @Column(name = "odometer_reading")
    private Integer odometerReading;

    @Column(name = "fuel_charge", nullable = false, precision = 10, scale = 2)
    private BigDecimal fuelCharge = BigDecimal.ZERO;

    @Column(name = "excess_km", nullable = false)
    private Integer excessKm = 0;

    @Column(name = "excess_km_charge", nullable = false, precision = 10, scale = 2)
    private BigDecimal excessKmCharge = BigDecimal.ZERO;

    @Column(name = "insurance_deductible", nullable = false, precision = 10, scale = 2)
    private BigDecimal insuranceDeductible = BigDecimal.ZERO;

    @Column(name = "photo_urls", columnDefinition = "TEXT")
    private String photoUrls;

    @Column(name = "late_hours", nullable = false)
    private Integer lateHours = 0;

    @Column(name = "late_fee", nullable = false, precision = 10, scale = 2)
    private BigDecimal lateFee = BigDecimal.ZERO;

    @Column(name = "damage_fee", nullable = false, precision = 10, scale = 2)
    private BigDecimal damageFee = BigDecimal.ZERO;

    @Column(name = "damage_notes", columnDefinition = "TEXT")
    private String damageNotes;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "processed_by_admin_id")
    private Admin processedByAdmin;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Booking getBooking() { return booking; }
    public void setBooking(Booking booking) { this.booking = booking; }
    public LocalDateTime getReturnedAt() { return returnedAt; }
    public void setReturnedAt(LocalDateTime returnedAt) { this.returnedAt = returnedAt; }
    public ConditionStatus getConditionStatus() { return conditionStatus; }
    public void setConditionStatus(ConditionStatus conditionStatus) { this.conditionStatus = conditionStatus; }
    public String getFuelLevel() { return fuelLevel; }
    public void setFuelLevel(String fuelLevel) { this.fuelLevel = fuelLevel; }
    public Integer getBatteryPercent() { return batteryPercent; }
    public void setBatteryPercent(Integer batteryPercent) { this.batteryPercent = batteryPercent; }
    public Integer getOdometerReading() { return odometerReading; }
    public void setOdometerReading(Integer odometerReading) { this.odometerReading = odometerReading; }
    public BigDecimal getFuelCharge() { return fuelCharge; }
    public void setFuelCharge(BigDecimal fuelCharge) { this.fuelCharge = fuelCharge; }
    public Integer getExcessKm() { return excessKm; }
    public void setExcessKm(Integer excessKm) { this.excessKm = excessKm; }
    public BigDecimal getExcessKmCharge() { return excessKmCharge; }
    public void setExcessKmCharge(BigDecimal excessKmCharge) { this.excessKmCharge = excessKmCharge; }
    public BigDecimal getInsuranceDeductible() { return insuranceDeductible; }
    public void setInsuranceDeductible(BigDecimal insuranceDeductible) { this.insuranceDeductible = insuranceDeductible; }
    public String getPhotoUrls() { return photoUrls; }
    public void setPhotoUrls(String photoUrls) { this.photoUrls = photoUrls; }
    public Integer getLateHours() { return lateHours; }
    public void setLateHours(Integer lateHours) { this.lateHours = lateHours; }
    public BigDecimal getLateFee() { return lateFee; }
    public void setLateFee(BigDecimal lateFee) { this.lateFee = lateFee; }
    public BigDecimal getDamageFee() { return damageFee; }
    public void setDamageFee(BigDecimal damageFee) { this.damageFee = damageFee; }
    public String getDamageNotes() { return damageNotes; }
    public void setDamageNotes(String damageNotes) { this.damageNotes = damageNotes; }
    public Admin getProcessedByAdmin() { return processedByAdmin; }
    public void setProcessedByAdmin(Admin processedByAdmin) { this.processedByAdmin = processedByAdmin; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
