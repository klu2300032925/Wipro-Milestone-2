package com.vehiclerental.service;

import com.vehiclerental.dto.VehicleDtos.VehicleRequest;
import com.vehiclerental.dto.VehicleDtos.VehicleResponse;
import com.vehiclerental.entity.Vehicle;
import com.vehiclerental.entity.VehicleBrand;
import com.vehiclerental.entity.VehicleCategory;
import com.vehiclerental.entity.enums.VehicleStatus;
import com.vehiclerental.exception.BadRequestException;
import com.vehiclerental.exception.ConflictException;
import com.vehiclerental.exception.ResourceNotFoundException;
import com.vehiclerental.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class VehicleService {

    private final VehicleRepository vehicleRepo;
    private final VehicleBrandRepository brandRepo;
    private final VehicleCategoryRepository categoryRepo;
    private final BookingRepository bookingRepo;
    private final MaintenanceRepository maintenanceRepo;
    private final FileStorageService fileStorageService;

    public VehicleService(VehicleRepository vehicleRepo,
                          VehicleBrandRepository brandRepo,
                          VehicleCategoryRepository categoryRepo,
                          BookingRepository bookingRepo,
                          MaintenanceRepository maintenanceRepo,
                          FileStorageService fileStorageService) {
        this.vehicleRepo = vehicleRepo;
        this.brandRepo = brandRepo;
        this.categoryRepo = categoryRepo;
        this.bookingRepo = bookingRepo;
        this.maintenanceRepo = maintenanceRepo;
        this.fileStorageService = fileStorageService;
    }

    public List<VehicleResponse> search(String q, Long categoryId, Long brandId,
                                        String fuelType, String transmission,
                                        Integer minSeats, BigDecimal maxDailyPrice,
                                        VehicleStatus status,
                                        LocalDateTime pickupDt, LocalDateTime returnDt,
                                        String sortBy) {
        List<Vehicle> list = vehicleRepo.searchVehicles(q, categoryId, brandId,
                fuelType, transmission, minSeats, maxDailyPrice, status);

        if (pickupDt != null && returnDt != null) {
            if (!returnDt.isAfter(pickupDt)) {
                throw new BadRequestException("Return date/time must be after pickup date/time.");
            }
            list = list.stream()
                    .filter(v -> v.getStatus() != VehicleStatus.MAINTENANCE)
                    .filter(v -> bookingRepo.countOverlappingBookings(v.getId(), pickupDt, returnDt, null) == 0)
                    .collect(Collectors.toList());
        }

        if ("price_asc".equalsIgnoreCase(sortBy)) {
            list.sort(Comparator.comparing(Vehicle::getDailyPrice));
        } else if ("price_desc".equalsIgnoreCase(sortBy)) {
            list.sort(Comparator.comparing(Vehicle::getDailyPrice).reversed());
        } else if ("year_desc".equalsIgnoreCase(sortBy)) {
            list.sort(Comparator.comparing(Vehicle::getManufacturingYear).reversed());
        } else if ("name_asc".equalsIgnoreCase(sortBy)) {
            list.sort(Comparator.comparing(Vehicle::getName, String.CASE_INSENSITIVE_ORDER));
        }

        return list.stream().map(this::toResponse).collect(Collectors.toList());
    }

    public VehicleResponse getById(Long id) {
        return toResponse(findEntity(id));
    }

    public Vehicle findEntity(Long id) {
        return vehicleRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with ID: " + id));
    }

    @Transactional
    public VehicleResponse create(VehicleRequest req) {
        String regNo = req.getRegistrationNumber().trim().toUpperCase();
        if (vehicleRepo.existsByRegistrationNumberIgnoreCase(regNo)) {
            throw new ConflictException("Registration number '" + regNo + "' already exists.");
        }
        VehicleBrand brand = brandRepo.findById(req.getBrandId())
                .orElseThrow(() -> new ResourceNotFoundException("Selected brand not found."));
        VehicleCategory category = categoryRepo.findById(req.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Selected category not found."));

        Vehicle v = new Vehicle();
        applyFields(v, req, brand, category, regNo);
        return toResponse(vehicleRepo.save(v));
    }

    @Transactional
    public VehicleResponse update(Long id, VehicleRequest req) {
        Vehicle v = findEntity(id);
        String regNo = req.getRegistrationNumber().trim().toUpperCase();
        if (!v.getRegistrationNumber().equalsIgnoreCase(regNo)
                && vehicleRepo.existsByRegistrationNumberIgnoreCase(regNo)) {
            throw new ConflictException("Registration number '" + regNo + "' already exists.");
        }
        VehicleBrand brand = brandRepo.findById(req.getBrandId())
                .orElseThrow(() -> new ResourceNotFoundException("Selected brand not found."));
        VehicleCategory category = categoryRepo.findById(req.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Selected category not found."));

        applyFields(v, req, brand, category, regNo);
        return toResponse(vehicleRepo.save(v));
    }

    @Transactional
    public VehicleResponse updateStatus(Long id, VehicleStatus status) {
        Vehicle v = findEntity(id);
        v.setStatus(status);
        return toResponse(vehicleRepo.save(v));
    }

    @Transactional
    public VehicleResponse uploadImage(Long id, MultipartFile file) {
        Vehicle v = findEntity(id);
        String url = fileStorageService.storeVehicleImage(file);
        v.setImageUrl(url);
        return toResponse(vehicleRepo.save(v));
    }

    @Transactional
    public void delete(Long id) {
        Vehicle v = findEntity(id);
        if (bookingRepo.existsByVehicleId(id)) {
            throw new ConflictException("Cannot delete vehicle because it has booking history. Mark it under MAINTENANCE instead.");
        }
        if (maintenanceRepo.existsByVehicleId(id)) {
            throw new ConflictException("Cannot delete vehicle because it has maintenance records.");
        }
        vehicleRepo.delete(v);
    }

    private void applyFields(Vehicle v, VehicleRequest req, VehicleBrand brand, VehicleCategory category, String regNo) {
        v.setName(req.getName().trim());
        v.setBrand(brand);
        v.setCategory(category);
        v.setSubType(req.getSubType() != null && !req.getSubType().isBlank() ? req.getSubType().trim() : null);
        v.setModel(req.getModel().trim());
        v.setRegistrationNumber(regNo);
        v.setFuelType(req.getFuelType().trim());
        v.setTransmission(req.getTransmission().trim());
        v.setSeatingCapacity(req.getSeatingCapacity());
        v.setManufacturingYear(req.getManufacturingYear());
        v.setDailyPrice(req.getDailyPrice());
        v.setHourlyPrice(req.getHourlyPrice());
        if (req.getImageUrl() != null && !req.getImageUrl().isBlank()) {
            v.setImageUrl(req.getImageUrl().trim());
        } else if (v.getImageUrl() == null || v.getImageUrl().isBlank()) {
            v.setImageUrl(defaultImageForCategory(category.getName()));
        }
        v.setDescription(req.getDescription());
        v.setColor(req.getColor());
        v.setMileage(req.getMileage());
        if (req.getCurrentFuelLevel() != null && !req.getCurrentFuelLevel().isBlank()) {
            v.setCurrentFuelLevel(req.getCurrentFuelLevel().trim());
        } else if (v.getCurrentFuelLevel() == null || v.getCurrentFuelLevel().isBlank()) {
            v.setCurrentFuelLevel("Electric".equalsIgnoreCase(req.getFuelType()) ? "95%" : "Full");
        }
        v.setCurrentBatteryPercent(req.getCurrentBatteryPercent() != null
                ? req.getCurrentBatteryPercent()
                : ("Electric".equalsIgnoreCase(req.getFuelType()) ? 95 : null));
        if (req.getStatus() != null) {
            v.setStatus(req.getStatus());
        }
    }

    private String defaultImageForCategory(String categoryName) {
        if (categoryName == null) return "/images/sedan.svg";
        String lower = categoryName.toLowerCase();
        if (lower.contains("three") || lower.contains("auto") || lower.contains("rickshaw")) return "/images/auto.svg";
        if (lower.contains("heavy-duty") || lower.contains("heavy duty")) return "/images/truck.svg";
        if (lower.contains("cargo") || lower.contains("heavy load")) return "/images/cargo.svg";
        if (lower.contains("passenger") || lower.contains("bus")) return "/images/bus.svg";
        if (lower.contains("commercial")) return "/images/commercial.svg";
        if (lower.contains("suv")) return "/images/suv.svg";
        if (lower.contains("electric")) return "/images/electric.svg";
        if (lower.contains("luxury")) return "/images/luxury.svg";
        if (lower.contains("hatch")) return "/images/hatchback.svg";
        if (lower.contains("scooter")) return "/images/scooter.svg";
        if (lower.contains("two") || lower.contains("bike")) return "/images/bike.svg";
        return "/images/sedan.svg";
    }

    public VehicleResponse toResponse(Vehicle v) {
        VehicleResponse r = new VehicleResponse();
        r.setId(v.getId());
        r.setName(v.getName());
        r.setBrandId(v.getBrand().getId());
        r.setBrandName(v.getBrand().getName());
        r.setCategoryId(v.getCategory().getId());
        r.setCategoryName(v.getCategory().getName());
        r.setSubType(v.getSubType());
        r.setModel(v.getModel());
        r.setRegistrationNumber(v.getRegistrationNumber());
        r.setFuelType(v.getFuelType());
        r.setTransmission(v.getTransmission());
        r.setSeatingCapacity(v.getSeatingCapacity());
        r.setManufacturingYear(v.getManufacturingYear());
        r.setDailyPrice(v.getDailyPrice());
        r.setHourlyPrice(v.getHourlyPrice());
        r.setImageUrl(v.getImageUrl());
        r.setDescription(v.getDescription());
        r.setColor(v.getColor());
        r.setMileage(v.getMileage());
        r.setCurrentFuelLevel(v.getCurrentFuelLevel());
        r.setCurrentBatteryPercent(v.getCurrentBatteryPercent());
        r.setStatus(v.getStatus());
        r.setCreatedAt(v.getCreatedAt());
        return r;
    }
}
