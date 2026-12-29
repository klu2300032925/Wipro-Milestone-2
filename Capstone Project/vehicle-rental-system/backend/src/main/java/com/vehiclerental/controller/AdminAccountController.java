package com.vehiclerental.controller;

import com.vehiclerental.dto.AuthDtos.AdminRegisterRequest;
import com.vehiclerental.dto.AuthDtos.AdminResponse;
import com.vehiclerental.security.CurrentUserService;
import com.vehiclerental.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/admins")
public class AdminAccountController {

    private final AuthService authService;
    private final CurrentUserService currentUserService;

    public AdminAccountController(AuthService authService, CurrentUserService currentUserService) {
        this.authService = authService;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public ResponseEntity<List<AdminResponse>> listAdmins() {
        return ResponseEntity.ok(authService.getAllAdmins());
    }

    @PostMapping
    public ResponseEntity<AdminResponse> createAdmin(@Valid @RequestBody AdminRegisterRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.adminCreateAdmin(req));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<AdminResponse> updateStatus(@PathVariable Long id,
                                                      @RequestBody Map<String, Boolean> body) {
        boolean active = Boolean.TRUE.equals(body.get("active"));
        return ResponseEntity.ok(authService.updateAdminActiveStatus(id, currentUserService.requireAdminId(), active));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteAdmin(@PathVariable Long id) {
        authService.deleteAdmin(id, currentUserService.requireAdminId());
        return ResponseEntity.ok(Map.of("message", "Admin account deleted successfully."));
    }
}
