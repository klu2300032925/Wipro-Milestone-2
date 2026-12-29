package com.vehiclerental.controller;

import com.vehiclerental.dto.OperationsDtos.MaintenanceRequest;
import com.vehiclerental.dto.OperationsDtos.MaintenanceResponse;
import com.vehiclerental.entity.enums.MaintenanceStatus;
import com.vehiclerental.service.MaintenanceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/maintenance")
public class AdminMaintenanceController {

    private final MaintenanceService maintenanceService;

    public AdminMaintenanceController(MaintenanceService maintenanceService) {
        this.maintenanceService = maintenanceService;
    }

    @GetMapping
    public ResponseEntity<List<MaintenanceResponse>> list(@RequestParam(required = false) MaintenanceStatus status) {
        return ResponseEntity.ok(maintenanceService.getAll(status));
    }

    @PostMapping
    public ResponseEntity<MaintenanceResponse> create(@Valid @RequestBody MaintenanceRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(maintenanceService.create(req));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MaintenanceResponse> update(@PathVariable Long id,
                                                      @Valid @RequestBody MaintenanceRequest req) {
        return ResponseEntity.ok(maintenanceService.update(id, req));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<MaintenanceResponse> updateStatus(@PathVariable Long id,
                                                            @RequestBody Map<String, String> body) {
        MaintenanceStatus status = MaintenanceStatus.valueOf(body.get("status").trim().toUpperCase());
        return ResponseEntity.ok(maintenanceService.updateStatus(id, status));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> delete(@PathVariable Long id) {
        maintenanceService.delete(id);
        return ResponseEntity.ok(Map.of("message", "Maintenance record deleted successfully."));
    }
}
