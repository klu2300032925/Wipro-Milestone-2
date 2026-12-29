package com.vehiclerental.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "incident_reports")
public class IncidentReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @Column(name = "report_type", nullable = false, length = 20)
    private String reportType = "BREAKDOWN"; // BREAKDOWN, ACCIDENT, DAMAGE

    @Column(nullable = false, length = 20)
    private String severity = "MEDIUM"; // LOW, MEDIUM, HIGH

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(length = 255)
    private String location;

    @Column(name = "photo_url", length = 500)
    private String photoUrl;

    @Column(name = "customer_fault", nullable = false)
    private boolean customerFault = false;

    @Column(name = "insurance_covered", nullable = false)
    private boolean insuranceCovered = false;

    @Column(name = "repair_estimate", nullable = false, precision = 10, scale = 2)
    private BigDecimal repairEstimate = BigDecimal.ZERO;

    @Column(name = "insurance_deductible", nullable = false, precision = 10, scale = 2)
    private BigDecimal insuranceDeductible = BigDecimal.ZERO;

    @Column(name = "customer_liability", nullable = false, precision = 10, scale = 2)
    private BigDecimal customerLiability = BigDecimal.ZERO;

    @Column(nullable = false, length = 20)
    private String status = "OPEN"; // OPEN, IN_REVIEW, RESOLVED, CLOSED

    @Column(name = "admin_notes", columnDefinition = "TEXT")
    private String adminNotes;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() { this.updatedAt = LocalDateTime.now(); }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Booking getBooking() { return booking; }
    public void setBooking(Booking booking) { this.booking = booking; }
    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }
    public Vehicle getVehicle() { return vehicle; }
    public void setVehicle(Vehicle vehicle) { this.vehicle = vehicle; }
    public String getReportType() { return reportType; }
    public void setReportType(String reportType) { this.reportType = reportType; }
    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }
    public boolean isCustomerFault() { return customerFault; }
    public void setCustomerFault(boolean customerFault) { this.customerFault = customerFault; }
    public boolean isInsuranceCovered() { return insuranceCovered; }
    public void setInsuranceCovered(boolean insuranceCovered) { this.insuranceCovered = insuranceCovered; }
    public BigDecimal getRepairEstimate() { return repairEstimate; }
    public void setRepairEstimate(BigDecimal repairEstimate) { this.repairEstimate = repairEstimate; }
    public BigDecimal getInsuranceDeductible() { return insuranceDeductible; }
    public void setInsuranceDeductible(BigDecimal insuranceDeductible) { this.insuranceDeductible = insuranceDeductible; }
    public BigDecimal getCustomerLiability() { return customerLiability; }
    public void setCustomerLiability(BigDecimal customerLiability) { this.customerLiability = customerLiability; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getAdminNotes() { return adminNotes; }
    public void setAdminNotes(String adminNotes) { this.adminNotes = adminNotes; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
