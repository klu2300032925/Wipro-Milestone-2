package com.vehiclerental.controller;

import com.vehiclerental.dto.VehicleDtos.*;
import com.vehiclerental.entity.VehicleBrand;
import com.vehiclerental.entity.VehicleCategory;
import com.vehiclerental.entity.enums.VehicleStatus;
import com.vehiclerental.service.CategoryBrandService;
import com.vehiclerental.service.VehicleService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminVehicleController {

    private final VehicleService vehicleService;
    private final CategoryBrandService categoryBrandService;

    public AdminVehicleController(VehicleService vehicleService, CategoryBrandService categoryBrandService) {
        this.vehicleService = vehicleService;
        this.categoryBrandService = categoryBrandService;
    }

    @GetMapping("/vehicles")
    public ResponseEntity<List<VehicleResponse>> listVehicles(@RequestParam(required = false) String q,
                                                              @RequestParam(required = false) VehicleStatus status) {
        return ResponseEntity.ok(vehicleService.search(q, null, null, null, null, null, null, status, null, null, null));
    }

    @PostMapping("/vehicles")
    public ResponseEntity<VehicleResponse> createVehicle(@Valid @RequestBody VehicleRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(vehicleService.create(req));
    }

    @PutMapping("/vehicles/{id}")
    public ResponseEntity<VehicleResponse> updateVehicle(@PathVariable Long id, @Valid @RequestBody VehicleRequest req) {
        return ResponseEntity.ok(vehicleService.update(id, req));
    }

    @PatchMapping("/vehicles/{id}/status")
    public ResponseEntity<VehicleResponse> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        VehicleStatus status = VehicleStatus.valueOf(body.get("status").trim().toUpperCase());
        return ResponseEntity.ok(vehicleService.updateStatus(id, status));
    }

    @PostMapping("/vehicles/{id}/image")
    public ResponseEntity<VehicleResponse> uploadImage(@PathVariable Long id, @RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(vehicleService.uploadImage(id, file));
    }

    @DeleteMapping("/vehicles/{id}")
    public ResponseEntity<Map<String, String>> deleteVehicle(@PathVariable Long id) {
        vehicleService.delete(id);
        return ResponseEntity.ok(Map.of("message", "Vehicle deleted successfully."));
    }

    // Categories
    @GetMapping("/categories")
    public ResponseEntity<List<VehicleCategory>> allCategories() {
        return ResponseEntity.ok(categoryBrandService.getAllCategories());
    }

    @PostMapping("/categories")
    public ResponseEntity<VehicleCategory> createCategory(@Valid @RequestBody CategoryRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categoryBrandService.createCategory(req));
    }

    @PutMapping("/categories/{id}")
    public ResponseEntity<VehicleCategory> updateCategory(@PathVariable Long id, @Valid @RequestBody CategoryRequest req) {
        return ResponseEntity.ok(categoryBrandService.updateCategory(id, req));
    }

    @DeleteMapping("/categories/{id}")
    public ResponseEntity<Map<String, String>> deleteCategory(@PathVariable Long id) {
        categoryBrandService.deleteCategory(id);
        return ResponseEntity.ok(Map.of("message", "Category deleted successfully."));
    }

    // Brands
    @GetMapping("/brands")
    public ResponseEntity<List<VehicleBrand>> allBrands() {
        return ResponseEntity.ok(categoryBrandService.getAllBrands());
    }

    @PostMapping("/brands")
    public ResponseEntity<VehicleBrand> createBrand(@Valid @RequestBody BrandRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categoryBrandService.createBrand(req));
    }

    @PutMapping("/brands/{id}")
    public ResponseEntity<VehicleBrand> updateBrand(@PathVariable Long id, @Valid @RequestBody BrandRequest req) {
        return ResponseEntity.ok(categoryBrandService.updateBrand(id, req));
    }

    @DeleteMapping("/brands/{id}")
    public ResponseEntity<Map<String, String>> deleteBrand(@PathVariable Long id) {
        categoryBrandService.deleteBrand(id);
        return ResponseEntity.ok(Map.of("message", "Brand deleted successfully."));
    }
}
