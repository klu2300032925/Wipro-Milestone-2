package com.vehiclerental.controller;

import com.vehiclerental.dto.OperationsDtos.PaymentRequest;
import com.vehiclerental.dto.OperationsDtos.PaymentResponse;
import com.vehiclerental.entity.enums.PaymentStatus;
import com.vehiclerental.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/payments")
public class AdminPaymentController {

    private final PaymentService paymentService;

    public AdminPaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping
    public ResponseEntity<List<PaymentResponse>> list(@RequestParam(required = false) PaymentStatus status,
                                                      @RequestParam(required = false) String q) {
        return ResponseEntity.ok(paymentService.searchAdmin(status, q));
    }

    @PostMapping
    public ResponseEntity<PaymentResponse> record(@Valid @RequestBody PaymentRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentService.adminRecordPayment(req));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<PaymentResponse> updateStatus(@PathVariable Long id,
                                                        @RequestBody Map<String, String> body) {
        PaymentStatus status = PaymentStatus.valueOf(body.get("status").trim().toUpperCase());
        return ResponseEntity.ok(paymentService.updateStatus(id, status));
    }

    @GetMapping("/{id}/receipt")
    public ResponseEntity<Map<String, Object>> receipt(@PathVariable Long id) {
        return ResponseEntity.ok(paymentService.getReceipt(id, null));
    }
}
