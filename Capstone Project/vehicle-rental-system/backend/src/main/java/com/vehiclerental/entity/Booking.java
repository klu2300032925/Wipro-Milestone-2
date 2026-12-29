package com.vehiclerental.entity;

import com.vehiclerental.entity.enums.BookingStatus;
import com.vehiclerental.entity.enums.RentalMode;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "bookings")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "booking_code", nullable = false, unique = true, length = 40)
    private String bookingCode;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "coupon_id")
    private Coupon coupon;

    @Column(name = "pickup_datetime", nullable = false)
    private LocalDateTime pickupDatetime;

    @Column(name = "return_datetime", nullable = false)
    private LocalDateTime returnDatetime;

    @Column(name = "actual_return_datetime")
    private LocalDateTime actualReturnDatetime;

    @Column(name = "pickup_location", nullable = false, length = 200)
    private String pickupLocation;

    @Column(name = "dropoff_location", nullable = false, length = 200)
    private String dropoffLocation;

    @Enumerated(EnumType.STRING)
    @Column(name = "rental_mode", nullable = false, length = 20)
    private RentalMode rentalMode = RentalMode.DAILY;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BookingStatus status = BookingStatus.PENDING;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "rejection_reason", length = 300)
    private String rejectionReason;

    @Column(name = "terms_accepted", nullable = false)
    private boolean termsAccepted = false;

    @Column(name = "terms_accepted_at")
    private LocalDateTime termsAcceptedAt;

    @Column(name = "unlimited_mileage", nullable = false)
    private boolean unlimitedMileage = false;

    @Column(name = "driving_option", nullable = false, length = 20)
    private String drivingOption = "SELF_DRIVE";

    @Column(name = "fuel_plan", nullable = false, length = 20)
    private String fuelPlan = "SAME_TO_SAME";

    @Column(name = "pickup_method", nullable = false, length = 25)
    private String pickupMethod = "HUB_PICKUP";

    @Column(name = "trip_protection", nullable = false)
    private boolean tripProtection = false;

    @Column(name = "cancellation_fee", nullable = false, precision = 10, scale = 2)
    private java.math.BigDecimal cancellationFee = java.math.BigDecimal.ZERO;

    @Column(name = "refund_amount", nullable = false, precision = 10, scale = 2)
    private java.math.BigDecimal refundAmount = java.math.BigDecimal.ZERO;

    @Column(name = "refund_status", nullable = false, length = 20)
    private String refundStatus = "NONE";

    @Column(name = "cancelled_at")
    private LocalDateTime cancelledAt;

    @OneToOne(mappedBy = "booking", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private RentalCharge rentalCharge;

    @OneToOne(mappedBy = "booking", fetch = FetchType.LAZY)
    private VehicleReturn vehicleReturn;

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
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getBookingCode() { return bookingCode; }
    public void setBookingCode(String bookingCode) { this.bookingCode = bookingCode; }
    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }
    public Vehicle getVehicle() { return vehicle; }
    public void setVehicle(Vehicle vehicle) { this.vehicle = vehicle; }
    public Coupon getCoupon() { return coupon; }
    public void setCoupon(Coupon coupon) { this.coupon = coupon; }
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
    public boolean isTermsAccepted() { return termsAccepted; }
    public void setTermsAccepted(boolean termsAccepted) { this.termsAccepted = termsAccepted; }
    public LocalDateTime getTermsAcceptedAt() { return termsAcceptedAt; }
    public void setTermsAcceptedAt(LocalDateTime termsAcceptedAt) { this.termsAcceptedAt = termsAcceptedAt; }
    public boolean isUnlimitedMileage() { return unlimitedMileage; }
    public void setUnlimitedMileage(boolean unlimitedMileage) { this.unlimitedMileage = unlimitedMileage; }
    public String getDrivingOption() { return drivingOption; }
    public void setDrivingOption(String drivingOption) { this.drivingOption = drivingOption; }
    public String getFuelPlan() { return fuelPlan; }
    public void setFuelPlan(String fuelPlan) { this.fuelPlan = fuelPlan; }
    public String getPickupMethod() { return pickupMethod; }
    public void setPickupMethod(String pickupMethod) { this.pickupMethod = pickupMethod; }
    public boolean isTripProtection() { return tripProtection; }
    public void setTripProtection(boolean tripProtection) { this.tripProtection = tripProtection; }
    public java.math.BigDecimal getCancellationFee() { return cancellationFee; }
    public void setCancellationFee(java.math.BigDecimal cancellationFee) { this.cancellationFee = cancellationFee; }
    public java.math.BigDecimal getRefundAmount() { return refundAmount; }
    public void setRefundAmount(java.math.BigDecimal refundAmount) { this.refundAmount = refundAmount; }
    public String getRefundStatus() { return refundStatus; }
    public void setRefundStatus(String refundStatus) { this.refundStatus = refundStatus; }
    public LocalDateTime getCancelledAt() { return cancelledAt; }
    public void setCancelledAt(LocalDateTime cancelledAt) { this.cancelledAt = cancelledAt; }
    public RentalCharge getRentalCharge() { return rentalCharge; }
    public void setRentalCharge(RentalCharge rentalCharge) { this.rentalCharge = rentalCharge; }
    public VehicleReturn getVehicleReturn() { return vehicleReturn; }
    public void setVehicleReturn(VehicleReturn vehicleReturn) { this.vehicleReturn = vehicleReturn; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
