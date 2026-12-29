package com.vehiclerental.controller;

import com.vehiclerental.security.CurrentUserService;
import com.vehiclerental.service.PolicyOperationsService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class PolicyAndOperationsController {

    private final PolicyOperationsService service;
    private final CurrentUserService currentUser;

    public PolicyAndOperationsController(PolicyOperationsService service, CurrentUserService currentUser) {
        this.service = service;
        this.currentUser = currentUser;
    }

    // ==================== PUBLIC POLICIES ====================
    @GetMapping("/policies")
    public ResponseEntity<List<Map<String, Object>>> publicPolicies() {
        return ResponseEntity.ok(service.getAllPolicies());
    }

    @GetMapping("/policies/category/{categoryId}")
    public ResponseEntity<Map<String, Object>> categoryPolicy(@PathVariable Long categoryId) {
        return ResponseEntity.ok(service.getPolicyByCategory(categoryId));
    }

    // ==================== ADMIN POLICIES ====================
    @GetMapping("/admin/policies")
    public ResponseEntity<List<Map<String, Object>>> adminPolicies() {
        return ResponseEntity.ok(service.getAllPolicies());
    }

    @PutMapping("/admin/policies/{id}")
    public ResponseEntity<Map<String, Object>> updatePolicy(@PathVariable Long id,
                                                            @RequestBody Map<String, Object> body) {
        return ResponseEntity.ok(service.updatePolicy(id, body));
    }

    // ==================== INSPECTIONS ====================
    @GetMapping("/admin/inspections")
    public ResponseEntity<List<Map<String, Object>>> allInspections() {
        return ResponseEntity.ok(service.getAllInspections());
    }

    @PostMapping("/admin/inspections")
    public ResponseEntity<Map<String, Object>> createInspection(
            @RequestParam Long bookingId,
            @RequestParam String inspectionType,
            @RequestParam(required = false) String fuelLevel,
            @RequestParam(required = false) Integer batteryPercent,
            @RequestParam(required = false) Integer odometerReading,
            @RequestParam(defaultValue = "GOOD") String conditionStatus,
            @RequestParam(required = false) String existingScratches,
            @RequestParam(required = false) String damageNotes,
            @RequestParam(required = false) List<MultipartFile> photos
    ) {
        Long adminId = currentUser.requireAdminId();
        return ResponseEntity.status(HttpStatus.CREATED).body(
                service.recordInspection(adminId, bookingId, inspectionType, fuelLevel,
                        batteryPercent, odometerReading, conditionStatus, existingScratches, damageNotes, photos)
        );
    }

    @GetMapping("/admin/bookings/{bookingId}/inspections")
    public ResponseEntity<List<Map<String, Object>>> adminBookingInspections(@PathVariable Long bookingId) {
        return ResponseEntity.ok(service.getBookingInspections(bookingId, null));
    }

    @GetMapping("/customer/bookings/{bookingId}/inspections")
    public ResponseEntity<List<Map<String, Object>>> customerBookingInspections(@PathVariable Long bookingId) {
        return ResponseEntity.ok(service.getBookingInspections(bookingId, currentUser.requireCustomerId()));
    }

    // ==================== INCIDENTS / BREAKDOWNS ====================
    @PostMapping("/customer/incidents")
    public ResponseEntity<Map<String, Object>> reportIncident(
            @RequestParam Long bookingId,
            @RequestParam(defaultValue = "BREAKDOWN") String reportType,
            @RequestParam(defaultValue = "MEDIUM") String severity,
            @RequestParam String description,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) MultipartFile photo
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                service.customerReportIncident(currentUser.requireCustomerId(), bookingId,
                        reportType, severity, description, location, photo)
        );
    }

    @GetMapping("/customer/incidents")
    public ResponseEntity<List<Map<String, Object>>> customerIncidents() {
        return ResponseEntity.ok(service.getCustomerIncidents(currentUser.requireCustomerId()));
    }

    @GetMapping("/admin/incidents")
    public ResponseEntity<List<Map<String, Object>>> adminIncidents() {
        return ResponseEntity.ok(service.getAllIncidents());
    }

    @PutMapping("/admin/incidents/{id}")
    public ResponseEntity<Map<String, Object>> updateIncident(@PathVariable Long id,
                                                              @RequestBody Map<String, Object> body) {
        return ResponseEntity.ok(service.adminUpdateIncident(id, body));
    }

    // ==================== BOOKING EXTENSIONS ====================
    @PostMapping("/customer/bookings/{bookingId}/extensions")
    public ResponseEntity<Map<String, Object>> requestExtension(
            @PathVariable Long bookingId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime requestedReturnDatetime,
            @RequestParam(required = false) String reason
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                service.requestExtension(currentUser.requireCustomerId(), bookingId, requestedReturnDatetime, reason)
        );
    }

    @GetMapping("/customer/extensions")
    public ResponseEntity<List<Map<String, Object>>> customerExtensions() {
        return ResponseEntity.ok(service.getCustomerExtensions(currentUser.requireCustomerId()));
    }

    @GetMapping("/admin/extensions")
    public ResponseEntity<List<Map<String, Object>>> adminExtensions() {
        return ResponseEntity.ok(service.getAllExtensions());
    }

    @PostMapping("/admin/extensions/{id}/decide")
    public ResponseEntity<Map<String, Object>> decideExtension(@PathVariable Long id,
                                                               @RequestBody Map<String, Object> body) {
        boolean approve = Boolean.TRUE.equals(body.get("approve"));
        String notes = body.get("adminNotes") == null ? null : String.valueOf(body.get("adminNotes"));
        return ResponseEntity.ok(service.decideExtension(id, approve, notes));
    }

    // ==================== DEPOSITS, REFUNDS & INVOICES ====================
    @PostMapping("/admin/bookings/{bookingId}/deposit-refund")
    public ResponseEntity<Map<String, Object>> depositRefund(@PathVariable Long bookingId,
                                                             @RequestBody Map<String, Object> body) {
        String status = body.get("status") == null ? "REFUNDED" : String.valueOf(body.get("status"));
        BigDecimal amt = body.get("refundedAmount") == null ? null : new BigDecimal(String.valueOf(body.get("refundedAmount")));
        return ResponseEntity.ok(service.processDepositRefund(bookingId, status, amt));
    }

    @PostMapping("/admin/bookings/{bookingId}/refund-complete")
    public ResponseEntity<Map<String, Object>> refundComplete(@PathVariable Long bookingId) {
        return ResponseEntity.ok(service.markCancelRefundComplete(bookingId));
    }

    @GetMapping("/customer/bookings/{bookingId}/invoice")
    public ResponseEntity<Map<String, Object>> customerInvoice(@PathVariable Long bookingId) {
        return ResponseEntity.ok(service.getBookingInvoice(bookingId, currentUser.requireCustomerId()));
    }

    @GetMapping("/admin/bookings/{bookingId}/invoice")
    public ResponseEntity<Map<String, Object>> adminInvoice(@PathVariable Long bookingId) {
        return ResponseEntity.ok(service.getBookingInvoice(bookingId, null));
    }
}
