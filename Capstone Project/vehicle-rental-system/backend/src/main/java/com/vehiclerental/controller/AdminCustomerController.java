package com.vehiclerental.controller;

import com.vehiclerental.dto.CustomerDtos.AdminUpdateCustomerRequest;
import com.vehiclerental.dto.CustomerDtos.CustomerResponse;
import com.vehiclerental.entity.enums.VerificationStatus;
import com.vehiclerental.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/customers")
public class AdminCustomerController {

    private final CustomerService customerService;

    public AdminCustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping
    public ResponseEntity<List<CustomerResponse>> list(@RequestParam(required = false) String q) {
        return ResponseEntity.ok(customerService.search(q));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> get(@PathVariable Long id) {
        return ResponseEntity.ok(customerService.getById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CustomerResponse> update(@PathVariable Long id,
                                                   @Valid @RequestBody AdminUpdateCustomerRequest req) {
        return ResponseEntity.ok(customerService.adminUpdateCustomer(id, req));
    }

    @PatchMapping("/{id}/verify")
    public ResponseEntity<CustomerResponse> verify(@PathVariable Long id,
                                                   @RequestBody Map<String, String> body) {
        VerificationStatus status = VerificationStatus.valueOf(body.get("status").trim().toUpperCase());
        return ResponseEntity.ok(customerService.updateVerification(id, status));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> delete(@PathVariable Long id) {
        customerService.deleteCustomer(id);
        return ResponseEntity.ok(Map.of("message", "Customer deleted successfully."));
    }
}
