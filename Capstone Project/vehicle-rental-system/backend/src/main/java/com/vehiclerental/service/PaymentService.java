package com.vehiclerental.service;

import com.vehiclerental.dto.OperationsDtos.PaymentRequest;
import com.vehiclerental.dto.OperationsDtos.PaymentResponse;
import com.vehiclerental.entity.Booking;
import com.vehiclerental.entity.Payment;
import com.vehiclerental.entity.RentalCharge;
import com.vehiclerental.entity.Vehicle;
import com.vehiclerental.entity.enums.BookingStatus;
import com.vehiclerental.entity.enums.PaymentStatus;
import com.vehiclerental.entity.enums.VehicleStatus;
import com.vehiclerental.exception.BadRequestException;
import com.vehiclerental.exception.ResourceNotFoundException;
import com.vehiclerental.exception.UnauthorizedException;
import com.vehiclerental.repository.BookingRepository;
import com.vehiclerental.repository.MaintenanceRepository;
import com.vehiclerental.repository.PaymentRepository;
import com.vehiclerental.repository.RentalChargeRepository;
import com.vehiclerental.repository.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepo;
    private final BookingRepository bookingRepo;
    private final VehicleRepository vehicleRepo;
    private final MaintenanceRepository maintenanceRepo;
    private final RentalChargeRepository chargeRepo;
    private final NotificationService notificationService;

    public PaymentService(PaymentRepository paymentRepo,
                          BookingRepository bookingRepo,
                          VehicleRepository vehicleRepo,
                          MaintenanceRepository maintenanceRepo,
                          RentalChargeRepository chargeRepo,
                          NotificationService notificationService) {
        this.paymentRepo = paymentRepo;
        this.bookingRepo = bookingRepo;
        this.vehicleRepo = vehicleRepo;
        this.maintenanceRepo = maintenanceRepo;
        this.chargeRepo = chargeRepo;
        this.notificationService = notificationService;
    }

    public List<PaymentResponse> searchAdmin(PaymentStatus status, String q) {
        return paymentRepo.search(status, q).stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<PaymentResponse> getCustomerPayments(Long customerId) {
        return paymentRepo.findByCustomerIdOrderByCreatedAtDesc(customerId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional
    public PaymentResponse customerPay(Long customerId, PaymentRequest req) {
        Booking b = bookingRepo.findById(req.getBookingId())
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found."));
        if (!b.getCustomer().getId().equals(customerId)) {
            throw new UnauthorizedException("You can only pay for your own bookings.");
        }
        if (b.getStatus() == BookingStatus.CANCELLED) {
            throw new BadRequestException("Cannot make payment for a cancelled booking.");
        }
        BigDecimal total = b.getRentalCharge() != null ? b.getRentalCharge().getTotalAmount() : BigDecimal.ZERO;
        BigDecimal paidAlready = paymentRepo.sumPaidByBookingId(b.getId());
        BigDecimal balance = total.subtract(paidAlready == null ? BigDecimal.ZERO : paidAlready).max(BigDecimal.ZERO);
        if (balance.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("This booking is already paid in full.");
        }
        BigDecimal amount = (req.getAmount() != null ? req.getAmount() : balance).setScale(2, RoundingMode.HALF_UP);
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Payment amount must be greater than zero.");
        }
        if (amount.compareTo(balance) > 0) {
            amount = balance;
        }

        Payment p = new Payment();
        p.setReceiptNumber(generateReceiptNumber());
        p.setBooking(b);
        p.setCustomer(b.getCustomer());
        p.setAmount(amount);
        p.setPaymentMethod(req.getPaymentMethod());
        p.setTransactionReference(req.getTransactionReference() != null && !req.getTransactionReference().isBlank()
                ? req.getTransactionReference().trim()
                : "TXN-" + UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase());
        p.setStatus(PaymentStatus.PAID);
        p.setPaidAt(LocalDateTime.now());
        p.setNotes(req.getNotes());
        Payment saved = paymentRepo.save(p);
        notificationService.notifyCustomer(
                b.getCustomer().getId(),
                "Payment Received: " + saved.getReceiptNumber(),
                "Payment of ₹" + saved.getAmount() + " via " + saved.getPaymentMethod() + " received for booking " + b.getBookingCode() + ".",
                "PAYMENT",
                saved.getReceiptNumber()
        );
        autoConfirmIfPaidInFull(b);
        return toResponse(saved);
    }

    @Transactional
    public PaymentResponse adminRecordPayment(PaymentRequest req) {
        Booking b = bookingRepo.findById(req.getBookingId())
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found."));
        BigDecimal total = b.getRentalCharge() != null ? b.getRentalCharge().getTotalAmount() : BigDecimal.ZERO;
        BigDecimal paidAlready = paymentRepo.sumPaidByBookingId(b.getId());
        BigDecimal balance = total.subtract(paidAlready == null ? BigDecimal.ZERO : paidAlready).max(BigDecimal.ZERO);

        BigDecimal amount = req.getAmount() != null ? req.getAmount() : balance;
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Payment amount must be greater than zero.");
        }

        PaymentStatus status = req.getStatus() != null ? req.getStatus() : PaymentStatus.PAID;
        Payment p = new Payment();
        p.setReceiptNumber(generateReceiptNumber());
        p.setBooking(b);
        p.setCustomer(b.getCustomer());
        p.setAmount(amount.setScale(2, RoundingMode.HALF_UP));
        p.setPaymentMethod(req.getPaymentMethod());
        p.setTransactionReference(req.getTransactionReference() != null && !req.getTransactionReference().isBlank()
                ? req.getTransactionReference().trim()
                : "ADM-" + UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase());
        p.setStatus(status);
        if (status == PaymentStatus.PAID) {
            p.setPaidAt(LocalDateTime.now());
        }
        p.setNotes(req.getNotes());
        Payment saved = paymentRepo.save(p);
        if (status == PaymentStatus.PAID) {
            autoConfirmIfPaidInFull(b);
        }
        return toResponse(saved);
    }

    @Transactional
    public PaymentResponse updateStatus(Long paymentId, PaymentStatus status) {
        Payment p = paymentRepo.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found."));
        p.setStatus(status);
        if (status == PaymentStatus.PAID && p.getPaidAt() == null) {
            p.setPaidAt(LocalDateTime.now());
        }
        Payment saved = paymentRepo.save(p);
        if (status == PaymentStatus.PAID) {
            autoConfirmIfPaidInFull(p.getBooking());
        }
        return toResponse(saved);
    }

    private void autoConfirmIfPaidInFull(Booking b) {
        if (b.getStatus() != BookingStatus.PENDING) return;
        BigDecimal total = b.getRentalCharge() != null ? b.getRentalCharge().getTotalAmount() : BigDecimal.ZERO;
        BigDecimal paid = paymentRepo.sumPaidByBookingId(b.getId());
        if (paid != null && total.compareTo(BigDecimal.ZERO) > 0 && paid.compareTo(total) >= 0) {
            b.setStatus(BookingStatus.CONFIRMED);
            bookingRepo.save(b);
            if (b.getRentalCharge() != null && b.getRentalCharge().getSecurityDeposit() != null
                    && b.getRentalCharge().getSecurityDeposit().compareTo(BigDecimal.ZERO) > 0
                    && "NOT_COLLECTED".equals(b.getRentalCharge().getDepositStatus())) {
                b.getRentalCharge().setDepositStatus("HELD");
                chargeRepo.save(b.getRentalCharge());
            }
            Vehicle v = b.getVehicle();
            if (maintenanceRepo.countInProgressByVehicleId(v.getId()) == 0) {
                v.setStatus(VehicleStatus.BOOKED);
                vehicleRepo.save(v);
            }
            notificationService.notifyCustomer(
                    b.getCustomer().getId(),
                    "Booking Confirmed: " + b.getBookingCode(),
                    "Payment verified! Your booking for " + v.getName() + " is now CONFIRMED. View your invoice anytime in My Bookings.",
                    "BOOKING_CONFIRMED",
                    b.getBookingCode()
            );
            notificationService.notifyAllAdmins(
                    "Booking Paid & Confirmed: " + b.getBookingCode(),
                    b.getCustomer().getFullName() + " completed payment for " + v.getName() + " (₹" + paid + ").",
                    "BOOKING_CONFIRMED",
                    b.getBookingCode()
            );
        }
    }

    public Map<String, Object> getReceipt(Long paymentId, Long requireCustomerId) {
        Payment p = paymentRepo.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found."));
        if (requireCustomerId != null && !p.getCustomer().getId().equals(requireCustomerId)) {
            throw new UnauthorizedException("You can only view your own payment receipts.");
        }
        Booking b = p.getBooking();
        RentalCharge rc = b.getRentalCharge();

        Map<String, Object> receipt = new LinkedHashMap<>();
        receipt.put("receiptNumber", p.getReceiptNumber());
        receipt.put("paymentId", p.getId());
        receipt.put("paymentStatus", p.getStatus().name());
        receipt.put("paymentMethod", p.getPaymentMethod().name());
        receipt.put("transactionReference", p.getTransactionReference());
        receipt.put("amountPaid", p.getAmount());
        receipt.put("paidAt", p.getPaidAt() != null ? p.getPaidAt() : p.getCreatedAt());
        receipt.put("customerName", p.getCustomer().getFullName());
        receipt.put("customerEmail", p.getCustomer().getEmail());
        receipt.put("customerPhone", p.getCustomer().getPhone());
        receipt.put("bookingCode", b.getBookingCode());
        receipt.put("vehicleName", b.getVehicle().getName());
        receipt.put("vehicleRegNo", b.getVehicle().getRegistrationNumber());
        receipt.put("pickupDatetime", b.getPickupDatetime());
        receipt.put("returnDatetime", b.getReturnDatetime());
        receipt.put("pickupLocation", b.getPickupLocation());
        receipt.put("dropoffLocation", b.getDropoffLocation());
        if (rc != null) {
            receipt.put("billingUnit", rc.getBillingUnit());
            receipt.put("unitsBilled", rc.getUnitsBilled());
            receipt.put("unitRate", rc.getUnitRate());
            receipt.put("baseAmount", rc.getBaseAmount());
            receipt.put("discountAmount", rc.getDiscountAmount());
            receipt.put("lateFee", rc.getLateFee());
            receipt.put("damageFee", rc.getDamageFee());
            receipt.put("taxAmount", rc.getTaxAmount());
            receipt.put("totalAmount", rc.getTotalAmount());
        }
        receipt.put("notes", p.getNotes());
        return receipt;
    }

    private String generateReceiptNumber() {
        String datePart = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        String rand = UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase();
        return "RCP-" + datePart + "-" + rand;
    }

    public PaymentResponse toResponse(Payment p) {
        PaymentResponse r = new PaymentResponse();
        r.setId(p.getId());
        r.setReceiptNumber(p.getReceiptNumber());
        r.setBookingId(p.getBooking().getId());
        r.setBookingCode(p.getBooking().getBookingCode());
        r.setCustomerId(p.getCustomer().getId());
        r.setCustomerName(p.getCustomer().getFullName());
        r.setCustomerEmail(p.getCustomer().getEmail());
        r.setVehicleName(p.getBooking().getVehicle().getName());
        r.setAmount(p.getAmount());
        r.setPaymentMethod(p.getPaymentMethod());
        r.setTransactionReference(p.getTransactionReference());
        r.setStatus(p.getStatus());
        r.setPaidAt(p.getPaidAt());
        r.setNotes(p.getNotes());
        r.setCreatedAt(p.getCreatedAt());
        return r;
    }
}
