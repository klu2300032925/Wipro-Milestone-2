package com.vehiclerental.controller;

import com.vehiclerental.dto.BookingDtos.BookingResponse;
import com.vehiclerental.dto.BookingDtos.ReturnVehicleRequest;
import com.vehiclerental.dto.BookingDtos.UpdateBookingRequest;
import com.vehiclerental.entity.enums.BookingStatus;
import com.vehiclerental.security.CurrentUserService;
import com.vehiclerental.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/bookings")
public class AdminBookingController {

    private final BookingService bookingService;
    private final CurrentUserService currentUserService;

    public AdminBookingController(BookingService bookingService, CurrentUserService currentUserService) {
        this.bookingService = bookingService;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public ResponseEntity<List<BookingResponse>> list(@RequestParam(required = false) BookingStatus status,
                                                      @RequestParam(required = false) String q) {
        return ResponseEntity.ok(bookingService.searchAdminBookings(status, q));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookingResponse> get(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.getAdminBooking(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BookingResponse> update(@PathVariable Long id,
                                                  @RequestBody UpdateBookingRequest req) {
        return ResponseEntity.ok(bookingService.adminUpdateBooking(id, req));
    }

    @PostMapping("/{id}/confirm")
    public ResponseEntity<BookingResponse> confirm(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.confirmBooking(id));
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<BookingResponse> reject(@PathVariable Long id,
                                                  @RequestBody(required = false) Map<String, String> body) {
        String reason = body != null ? body.get("reason") : null;
        return ResponseEntity.ok(bookingService.rejectBooking(id, reason));
    }

    @PostMapping("/{id}/activate")
    public ResponseEntity<BookingResponse> activate(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.activateBooking(id));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<BookingResponse> cancel(@PathVariable Long id,
                                                  @RequestBody(required = false) Map<String, String> body) {
        String reason = body != null ? body.get("reason") : null;
        return ResponseEntity.ok(bookingService.adminCancelBooking(id, reason));
    }

    @PostMapping("/{id}/return")
    public ResponseEntity<BookingResponse> processReturn(@PathVariable Long id,
                                                         @Valid @RequestBody ReturnVehicleRequest req) {
        Long adminId = currentUserService.requireAdminId();
        return ResponseEntity.ok(bookingService.processReturn(id, adminId, req));
    }
}
