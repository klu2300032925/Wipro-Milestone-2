package com.vehiclerental.service;

import com.vehiclerental.dto.OperationsDtos.MaintenanceRequest;
import com.vehiclerental.dto.OperationsDtos.MaintenanceResponse;
import com.vehiclerental.entity.Maintenance;
import com.vehiclerental.entity.Vehicle;
import com.vehiclerental.entity.enums.MaintenanceStatus;
import com.vehiclerental.entity.enums.VehicleStatus;
import com.vehiclerental.exception.ResourceNotFoundException;
import com.vehiclerental.repository.BookingRepository;
import com.vehiclerental.repository.MaintenanceRepository;
import com.vehiclerental.repository.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MaintenanceService {

    private final MaintenanceRepository maintenanceRepo;
    private final VehicleRepository vehicleRepo;
    private final BookingRepository bookingRepo;

    public MaintenanceService(MaintenanceRepository maintenanceRepo,
                              VehicleRepository vehicleRepo,
                              BookingRepository bookingRepo) {
        this.maintenanceRepo = maintenanceRepo;
        this.vehicleRepo = vehicleRepo;
        this.bookingRepo = bookingRepo;
    }

    public List<MaintenanceResponse> getAll(MaintenanceStatus status) {
        List<Maintenance> list = status != null
                ? maintenanceRepo.findByStatusOrderByServiceDateDesc(status)
                : maintenanceRepo.findAllByOrderByServiceDateDescCreatedAtDesc();
        return list.stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional
    public MaintenanceResponse create(MaintenanceRequest req) {
        Vehicle vehicle = vehicleRepo.findById(req.getVehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found."));
        Maintenance m = new Maintenance();
        applyFields(m, req, vehicle);
        m = maintenanceRepo.save(m);
        syncVehicle(vehicle);
        return toResponse(m);
    }

    @Transactional
    public MaintenanceResponse update(Long id, MaintenanceRequest req) {
        Maintenance m = maintenanceRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance record not found."));
        Vehicle previousVehicle = m.getVehicle();
        Vehicle newVehicle = vehicleRepo.findById(req.getVehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found."));
        applyFields(m, req, newVehicle);
        if (m.getStatus() == MaintenanceStatus.COMPLETED && m.getActualCompletionDate() == null) {
            m.setActualCompletionDate(LocalDate.now());
        }
        m = maintenanceRepo.save(m);
        syncVehicle(newVehicle);
        if (!previousVehicle.getId().equals(newVehicle.getId())) {
            syncVehicle(previousVehicle);
        }
        return toResponse(m);
    }

    @Transactional
    public MaintenanceResponse updateStatus(Long id, MaintenanceStatus status) {
        Maintenance m = maintenanceRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance record not found."));
        m.setStatus(status);
        if (status == MaintenanceStatus.COMPLETED && m.getActualCompletionDate() == null) {
            m.setActualCompletionDate(LocalDate.now());
        }
        m = maintenanceRepo.save(m);
        syncVehicle(m.getVehicle());
        return toResponse(m);
    }

    @Transactional
    public void delete(Long id) {
        Maintenance m = maintenanceRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance record not found."));
        Vehicle v = m.getVehicle();
        maintenanceRepo.delete(m);
        syncVehicle(v);
    }

    private void applyFields(Maintenance m, MaintenanceRequest req, Vehicle vehicle) {
        m.setVehicle(vehicle);
        m.setTitle(req.getTitle().trim());
        m.setDescription(req.getDescription());
        m.setServiceType(req.getServiceType().trim());
        m.setCost(req.getCost());
        m.setServiceDate(req.getServiceDate());
        m.setExpectedCompletionDate(req.getExpectedCompletionDate());
        m.setActualCompletionDate(req.getActualCompletionDate());
        m.setVendorName(req.getVendorName());
        if (req.getStatus() != null) {
            m.setStatus(req.getStatus());
        }
    }

    private void syncVehicle(Vehicle vehicle) {
        long inProgress = maintenanceRepo.countInProgressByVehicleId(vehicle.getId());
        if (inProgress > 0) {
            vehicle.setStatus(VehicleStatus.MAINTENANCE);
        } else {
            long activeBookings = bookingRepo.countActiveOrConfirmedByVehicle(vehicle.getId());
            vehicle.setStatus(activeBookings > 0 ? VehicleStatus.BOOKED : VehicleStatus.AVAILABLE);
        }
        vehicleRepo.save(vehicle);
    }

    public MaintenanceResponse toResponse(Maintenance m) {
        MaintenanceResponse r = new MaintenanceResponse();
        r.setId(m.getId());
        r.setVehicleId(m.getVehicle().getId());
        r.setVehicleName(m.getVehicle().getName());
        r.setVehicleRegNo(m.getVehicle().getRegistrationNumber());
        r.setTitle(m.getTitle());
        r.setDescription(m.getDescription());
        r.setServiceType(m.getServiceType());
        r.setCost(m.getCost());
        r.setServiceDate(m.getServiceDate());
        r.setExpectedCompletionDate(m.getExpectedCompletionDate());
        r.setActualCompletionDate(m.getActualCompletionDate());
        r.setVendorName(m.getVendorName());
        r.setStatus(m.getStatus());
        r.setCreatedAt(m.getCreatedAt());
        return r;
    }
}
