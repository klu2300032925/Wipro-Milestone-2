package com.vehiclerental.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "vehicle_inspections")
public class VehicleInspection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @Column(name = "inspection_type", nullable = false, length = 20)
    private String inspectionType; // PICKUP or RETURN

    @Column(name = "fuel_level", length = 20)
    private String fuelLevel;

    @Column(name = "battery_percent")
    private Integer batteryPercent;

    @Column(name = "odometer_reading")
    private Integer odometerReading;

    @Column(name = "condition_status", nullable = false, length = 30)
    private String conditionStatus = "GOOD";

    @Column(name = "existing_scratches", columnDefinition = "TEXT")
    private String existingScratches;

    @Column(name = "damage_notes", columnDefinition = "TEXT")
    private String damageNotes;

    @Column(name = "photo_urls", columnDefinition = "TEXT")
    private String photoUrls;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "inspected_by_admin_id")
    private Admin inspectedByAdmin;

    @Column(name = "inspected_at", nullable = false)
    private LocalDateTime inspectedAt;

    @PrePersist
    protected void onCreate() {
        if (this.inspectedAt == null) this.inspectedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Booking getBooking() { return booking; }
    public void setBooking(Booking booking) { this.booking = booking; }
    public String getInspectionType() { return inspectionType; }
    public void setInspectionType(String inspectionType) { this.inspectionType = inspectionType; }
    public String getFuelLevel() { return fuelLevel; }
    public void setFuelLevel(String fuelLevel) { this.fuelLevel = fuelLevel; }
    public Integer getBatteryPercent() { return batteryPercent; }
    public void setBatteryPercent(Integer batteryPercent) { this.batteryPercent = batteryPercent; }
    public Integer getOdometerReading() { return odometerReading; }
    public void setOdometerReading(Integer odometerReading) { this.odometerReading = odometerReading; }
    public String getConditionStatus() { return conditionStatus; }
    public void setConditionStatus(String conditionStatus) { this.conditionStatus = conditionStatus; }
    public String getExistingScratches() { return existingScratches; }
    public void setExistingScratches(String existingScratches) { this.existingScratches = existingScratches; }
    public String getDamageNotes() { return damageNotes; }
    public void setDamageNotes(String damageNotes) { this.damageNotes = damageNotes; }
    public String getPhotoUrls() { return photoUrls; }
    public void setPhotoUrls(String photoUrls) { this.photoUrls = photoUrls; }
    public Admin getInspectedByAdmin() { return inspectedByAdmin; }
    public void setInspectedByAdmin(Admin inspectedByAdmin) { this.inspectedByAdmin = inspectedByAdmin; }
    public LocalDateTime getInspectedAt() { return inspectedAt; }
    public void setInspectedAt(LocalDateTime inspectedAt) { this.inspectedAt = inspectedAt; }
}
