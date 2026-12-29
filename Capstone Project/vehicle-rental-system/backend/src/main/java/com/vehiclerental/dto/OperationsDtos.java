package com.vehiclerental.dto;

import com.vehiclerental.entity.enums.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class OperationsDtos {

    public static class PaymentRequest {
        @NotNull(message = "Booking ID is required")
        private Long bookingId;
        @DecimalMin("0.01")
        private BigDecimal amount;
        @NotNull(message = "Payment method is required")
        private PaymentMethod paymentMethod;
        private String transactionReference;
        private PaymentStatus status;
        private String notes;

        public Long getBookingId() { return bookingId; }
        public void setBookingId(Long bookingId) { this.bookingId = bookingId; }
        public BigDecimal getAmount() { return amount; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }
        public PaymentMethod getPaymentMethod() { return paymentMethod; }
        public void setPaymentMethod(PaymentMethod paymentMethod) { this.paymentMethod = paymentMethod; }
        public String getTransactionReference() { return transactionReference; }
        public void setTransactionReference(String transactionReference) { this.transactionReference = transactionReference; }
        public PaymentStatus getStatus() { return status; }
        public void setStatus(PaymentStatus status) { this.status = status; }
        public String getNotes() { return notes; }
        public void setNotes(String notes) { this.notes = notes; }
    }

    public static class PaymentResponse {
        private Long id;
        private String receiptNumber;
        private Long bookingId;
        private String bookingCode;
        private Long customerId;
        private String customerName;
        private String customerEmail;
        private String vehicleName;
        private BigDecimal amount;
        private PaymentMethod paymentMethod;
        private String transactionReference;
        private PaymentStatus status;
        private LocalDateTime paidAt;
        private String notes;
        private LocalDateTime createdAt;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getReceiptNumber() { return receiptNumber; }
        public void setReceiptNumber(String receiptNumber) { this.receiptNumber = receiptNumber; }
        public Long getBookingId() { return bookingId; }
        public void setBookingId(Long bookingId) { this.bookingId = bookingId; }
        public String getBookingCode() { return bookingCode; }
        public void setBookingCode(String bookingCode) { this.bookingCode = bookingCode; }
        public Long getCustomerId() { return customerId; }
        public void setCustomerId(Long customerId) { this.customerId = customerId; }
        public String getCustomerName() { return customerName; }
        public void setCustomerName(String customerName) { this.customerName = customerName; }
        public String getCustomerEmail() { return customerEmail; }
        public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }
        public String getVehicleName() { return vehicleName; }
        public void setVehicleName(String vehicleName) { this.vehicleName = vehicleName; }
        public BigDecimal getAmount() { return amount; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }
        public PaymentMethod getPaymentMethod() { return paymentMethod; }
        public void setPaymentMethod(PaymentMethod paymentMethod) { this.paymentMethod = paymentMethod; }
        public String getTransactionReference() { return transactionReference; }
        public void setTransactionReference(String transactionReference) { this.transactionReference = transactionReference; }
        public PaymentStatus getStatus() { return status; }
        public void setStatus(PaymentStatus status) { this.status = status; }
        public LocalDateTime getPaidAt() { return paidAt; }
        public void setPaidAt(LocalDateTime paidAt) { this.paidAt = paidAt; }
        public String getNotes() { return notes; }
        public void setNotes(String notes) { this.notes = notes; }
        public LocalDateTime getCreatedAt() { return createdAt; }
        public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    }

    public static class CouponRequest {
        @NotBlank(message = "Coupon code is required")
        @Size(max = 40)
        private String code;
        private String description;
        @NotNull(message = "Discount type is required")
        private DiscountType discountType;
        @NotNull(message = "Discount value is required")
        @DecimalMin("0.01")
        private BigDecimal discountValue;
        @DecimalMin("0.00")
        private BigDecimal minBookingAmount = BigDecimal.ZERO;
        @DecimalMin("0.01")
        private BigDecimal maxDiscountAmount;
        @NotNull(message = "Valid from date is required")
        private LocalDate validFrom;
        @NotNull(message = "Valid until date is required")
        private LocalDate validUntil;
        @Min(1)
        private Integer usageLimit;
        private Boolean active = true;

        public String getCode() { return code; }
        public void setCode(String code) { this.code = code; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public DiscountType getDiscountType() { return discountType; }
        public void setDiscountType(DiscountType discountType) { this.discountType = discountType; }
        public BigDecimal getDiscountValue() { return discountValue; }
        public void setDiscountValue(BigDecimal discountValue) { this.discountValue = discountValue; }
        public BigDecimal getMinBookingAmount() { return minBookingAmount; }
        public void setMinBookingAmount(BigDecimal minBookingAmount) { this.minBookingAmount = minBookingAmount; }
        public BigDecimal getMaxDiscountAmount() { return maxDiscountAmount; }
        public void setMaxDiscountAmount(BigDecimal maxDiscountAmount) { this.maxDiscountAmount = maxDiscountAmount; }
        public LocalDate getValidFrom() { return validFrom; }
        public void setValidFrom(LocalDate validFrom) { this.validFrom = validFrom; }
        public LocalDate getValidUntil() { return validUntil; }
        public void setValidUntil(LocalDate validUntil) { this.validUntil = validUntil; }
        public Integer getUsageLimit() { return usageLimit; }
        public void setUsageLimit(Integer usageLimit) { this.usageLimit = usageLimit; }
        public Boolean getActive() { return active; }
        public void setActive(Boolean active) { this.active = active; }
    }

    public static class MaintenanceRequest {
        @NotNull(message = "Vehicle ID is required")
        private Long vehicleId;
        @NotBlank(message = "Maintenance title is required")
        @Size(max = 120)
        private String title;
        private String description;
        @NotBlank(message = "Service type is required")
        private String serviceType;
        @NotNull(message = "Cost is required")
        @DecimalMin("0.00")
        private BigDecimal cost;
        @NotNull(message = "Service date is required")
        private LocalDate serviceDate;
        private LocalDate expectedCompletionDate;
        private LocalDate actualCompletionDate;
        private String vendorName;
        private MaintenanceStatus status = MaintenanceStatus.IN_PROGRESS;

        public Long getVehicleId() { return vehicleId; }
        public void setVehicleId(Long vehicleId) { this.vehicleId = vehicleId; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getServiceType() { return serviceType; }
        public void setServiceType(String serviceType) { this.serviceType = serviceType; }
        public BigDecimal getCost() { return cost; }
        public void setCost(BigDecimal cost) { this.cost = cost; }
        public LocalDate getServiceDate() { return serviceDate; }
        public void setServiceDate(LocalDate serviceDate) { this.serviceDate = serviceDate; }
        public LocalDate getExpectedCompletionDate() { return expectedCompletionDate; }
        public void setExpectedCompletionDate(LocalDate expectedCompletionDate) { this.expectedCompletionDate = expectedCompletionDate; }
        public LocalDate getActualCompletionDate() { return actualCompletionDate; }
        public void setActualCompletionDate(LocalDate actualCompletionDate) { this.actualCompletionDate = actualCompletionDate; }
        public String getVendorName() { return vendorName; }
        public void setVendorName(String vendorName) { this.vendorName = vendorName; }
        public MaintenanceStatus getStatus() { return status; }
        public void setStatus(MaintenanceStatus status) { this.status = status; }
    }

    public static class MaintenanceResponse {
        private Long id;
        private Long vehicleId;
        private String vehicleName;
        private String vehicleRegNo;
        private String title;
        private String description;
        private String serviceType;
        private BigDecimal cost;
        private LocalDate serviceDate;
        private LocalDate expectedCompletionDate;
        private LocalDate actualCompletionDate;
        private String vendorName;
        private MaintenanceStatus status;
        private LocalDateTime createdAt;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Long getVehicleId() { return vehicleId; }
        public void setVehicleId(Long vehicleId) { this.vehicleId = vehicleId; }
        public String getVehicleName() { return vehicleName; }
        public void setVehicleName(String vehicleName) { this.vehicleName = vehicleName; }
        public String getVehicleRegNo() { return vehicleRegNo; }
        public void setVehicleRegNo(String vehicleRegNo) { this.vehicleRegNo = vehicleRegNo; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getServiceType() { return serviceType; }
        public void setServiceType(String serviceType) { this.serviceType = serviceType; }
        public BigDecimal getCost() { return cost; }
        public void setCost(BigDecimal cost) { this.cost = cost; }
        public LocalDate getServiceDate() { return serviceDate; }
        public void setServiceDate(LocalDate serviceDate) { this.serviceDate = serviceDate; }
        public LocalDate getExpectedCompletionDate() { return expectedCompletionDate; }
        public void setExpectedCompletionDate(LocalDate expectedCompletionDate) { this.expectedCompletionDate = expectedCompletionDate; }
        public LocalDate getActualCompletionDate() { return actualCompletionDate; }
        public void setActualCompletionDate(LocalDate actualCompletionDate) { this.actualCompletionDate = actualCompletionDate; }
        public String getVendorName() { return vendorName; }
        public void setVendorName(String vendorName) { this.vendorName = vendorName; }
        public MaintenanceStatus getStatus() { return status; }
        public void setStatus(MaintenanceStatus status) { this.status = status; }
        public LocalDateTime getCreatedAt() { return createdAt; }
        public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    }
}
