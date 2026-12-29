package com.vehiclerental.controller;

import com.vehiclerental.dto.BookingDtos.BookingResponse;
import com.vehiclerental.dto.BookingDtos.CreateBookingRequest;
import com.vehiclerental.dto.CustomerDtos.CustomerResponse;
import com.vehiclerental.dto.CustomerDtos.UpdateProfileRequest;
import com.vehiclerental.dto.OperationsDtos.PaymentRequest;
import com.vehiclerental.dto.OperationsDtos.PaymentResponse;
import com.vehiclerental.security.CurrentUserService;
import com.vehiclerental.service.BookingService;
import com.vehiclerental.service.CustomerService;
import com.vehiclerental.service.PaymentService;
import com.vehiclerental.service.ReportService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/customer")
public class CustomerController {

    private final CurrentUserService currentUserService;
    private final CustomerService customerService;
    private final BookingService bookingService;
    private final PaymentService paymentService;
    private final ReportService reportService;

    public CustomerController(CurrentUserService currentUserService,
                              CustomerService customerService,
                              BookingService bookingService,
                              PaymentService paymentService,
                              ReportService reportService) {
        this.currentUserService = currentUserService;
        this.customerService = customerService;
        this.bookingService = bookingService;
        this.paymentService = paymentService;
        this.reportService = reportService;
    }

    @GetMapping("/summary")
    public ResponseEntity<Map<String, Object>> summary() {
        return ResponseEntity.ok(reportService.getCustomerSummary(currentUserService.requireCustomerId()));
    }

    @GetMapping("/profile")
    public ResponseEntity<CustomerResponse> getProfile() {
        return ResponseEntity.ok(customerService.getById(currentUserService.requireCustomerId()));
    }

    @PutMapping("/profile")
    public ResponseEntity<CustomerResponse> updateProfile(@Valid @RequestBody UpdateProfileRequest req) {
        return ResponseEntity.ok(customerService.updateOwnProfile(currentUserService.requireCustomerId(), req));
    }

    @GetMapping("/bookings")
    public ResponseEntity<List<BookingResponse>> getBookings() {
        return ResponseEntity.ok(bookingService.getCustomerBookings(currentUserService.requireCustomerId()));
    }

    @GetMapping("/bookings/{id}")
    public ResponseEntity<BookingResponse> getBooking(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.getCustomerBooking(currentUserService.requireCustomerId(), id));
    }

    @PostMapping("/bookings")
    public ResponseEntity<BookingResponse> createBooking(@Valid @RequestBody CreateBookingRequest req) {
        Long customerId = currentUserService.requireCustomerId();
        return ResponseEntity.status(HttpStatus.CREATED).body(bookingService.createBooking(customerId, req));
    }

    @PostMapping("/bookings/{id}/cancel")
    public ResponseEntity<BookingResponse> cancelBooking(@PathVariable Long id,
                                                         @RequestBody(required = false) Map<String, String> body) {
        String reason = body != null ? body.get("reason") : null;
        return ResponseEntity.ok(bookingService.cancelCustomerBooking(currentUserService.requireCustomerId(), id, reason));
    }

    @GetMapping("/payments")
    public ResponseEntity<List<PaymentResponse>> getPayments() {
        return ResponseEntity.ok(paymentService.getCustomerPayments(currentUserService.requireCustomerId()));
    }

    @PostMapping("/payments/pay")
    public ResponseEntity<PaymentResponse> payBooking(@Valid @RequestBody PaymentRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(paymentService.customerPay(currentUserService.requireCustomerId(), req));
    }

    @GetMapping("/payments/{id}/receipt")
    public ResponseEntity<Map<String, Object>> getReceipt(@PathVariable Long id) {
        return ResponseEntity.ok(paymentService.getReceipt(id, currentUserService.requireCustomerId()));
    }
}
