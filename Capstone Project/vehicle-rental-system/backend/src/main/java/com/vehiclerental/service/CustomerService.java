package com.vehiclerental.service;

import com.vehiclerental.dto.CustomerDtos.*;
import com.vehiclerental.entity.Customer;
import com.vehiclerental.entity.enums.VerificationStatus;
import com.vehiclerental.exception.ConflictException;
import com.vehiclerental.exception.ResourceNotFoundException;
import com.vehiclerental.repository.BookingRepository;
import com.vehiclerental.repository.CustomerRepository;
import com.vehiclerental.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CustomerService {

    private final CustomerRepository customerRepo;
    private final BookingRepository bookingRepo;
    private final PaymentRepository paymentRepo;

    public CustomerService(CustomerRepository customerRepo,
                           BookingRepository bookingRepo,
                           PaymentRepository paymentRepo) {
        this.customerRepo = customerRepo;
        this.bookingRepo = bookingRepo;
        this.paymentRepo = paymentRepo;
    }

    public List<CustomerResponse> search(String q) {
        return customerRepo.search(q).stream().map(this::toResponse).collect(Collectors.toList());
    }

    public Customer findEntity(Long id) {
        return customerRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + id));
    }

    public CustomerResponse getById(Long id) {
        return toResponse(findEntity(id));
    }

    @Transactional
    public CustomerResponse updateOwnProfile(Long customerId, UpdateProfileRequest req) {
        Customer c = findEntity(customerId);
        applyProfileUpdates(c, req);
        return toResponse(customerRepo.save(c));
    }

    @Transactional
    public CustomerResponse adminUpdateCustomer(Long customerId, AdminUpdateCustomerRequest req) {
        Customer c = findEntity(customerId);
        applyProfileUpdates(c, req);
        if (req.getActive() != null) {
            c.setActive(req.getActive());
        }
        if (req.getVerificationStatus() != null) {
            c.setVerificationStatus(req.getVerificationStatus());
        }
        return toResponse(customerRepo.save(c));
    }

    @Transactional
    public CustomerResponse updateVerification(Long customerId, VerificationStatus status) {
        Customer c = findEntity(customerId);
        c.setVerificationStatus(status);
        return toResponse(customerRepo.save(c));
    }

    @Transactional
    public void deleteCustomer(Long customerId) {
        Customer c = findEntity(customerId);
        if (bookingRepo.existsByCustomerId(customerId) || paymentRepo.existsByCustomerId(customerId)) {
            throw new ConflictException("Cannot delete customer with existing bookings or payments. Disable the account instead.");
        }
        customerRepo.delete(c);
    }

    private void applyProfileUpdates(Customer c, UpdateProfileRequest req) {
        String license = trimToNull(req.getDrivingLicenseNumber());
        if (license != null && !license.equalsIgnoreCase(c.getDrivingLicenseNumber())
                && customerRepo.existsByDrivingLicenseNumberIgnoreCase(license)) {
            throw new ConflictException("Driving license number is already registered to another customer.");
        }
        boolean docsChanged = !eq(license, c.getDrivingLicenseNumber())
                || !eq(trimToNull(req.getIdProofNumber()), c.getIdProofNumber());

        c.setFullName(req.getFullName().trim());
        c.setPhone(req.getPhone().trim());
        c.setAddress(trimToNull(req.getAddress()));
        c.setDateOfBirth(req.getDateOfBirth());
        c.setDrivingLicenseNumber(license);
        c.setLicenseExpiryDate(req.getLicenseExpiryDate());
        c.setIdProofType(trimToNull(req.getIdProofType()));
        c.setIdProofNumber(trimToNull(req.getIdProofNumber()));

        if (docsChanged && c.getVerificationStatus() == VerificationStatus.REJECTED) {
            c.setVerificationStatus(VerificationStatus.PENDING);
        }
    }

    public CustomerResponse toResponse(Customer c) {
        CustomerResponse r = new CustomerResponse();
        r.setId(c.getId());
        r.setFullName(c.getFullName());
        r.setEmail(c.getEmail());
        r.setPhone(c.getPhone());
        r.setAddress(c.getAddress());
        r.setDateOfBirth(c.getDateOfBirth());
        r.setDrivingLicenseNumber(c.getDrivingLicenseNumber());
        r.setLicenseExpiryDate(c.getLicenseExpiryDate());
        r.setIdProofType(c.getIdProofType());
        r.setIdProofNumber(c.getIdProofNumber());
        r.setVerificationStatus(c.getVerificationStatus());
        r.setActive(c.isActive());
        r.setCreatedAt(c.getCreatedAt());
        return r;
    }

    private String trimToNull(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }

    private boolean eq(String a, String b) {
        if (a == null && b == null) return true;
        if (a == null || b == null) return false;
        return a.equalsIgnoreCase(b);
    }
}
