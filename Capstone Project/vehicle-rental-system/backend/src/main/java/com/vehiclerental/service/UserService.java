package com.vehiclerental.service;

import com.vehiclerental.dto.CustomerDtos.CustomerResponse;
import com.vehiclerental.dto.CustomerDtos.UpdateProfileRequest;
import com.vehiclerental.repository.AdminRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * UserService facade aligning cleanly with the required 6-service architecture:
 * AuthService, UserService, VehicleService, BookingService, PaymentService, NotificationService.
 */
@Service
public class UserService {

    private final CustomerService customerService;
    private final AdminRepository adminRepository;

    public UserService(CustomerService customerService, AdminRepository adminRepository) {
        this.customerService = customerService;
        this.adminRepository = adminRepository;
    }

    public List<CustomerResponse> searchCustomers(String query) {
        return customerService.search(query);
    }

    public CustomerResponse getCustomerProfile(Long customerId) {
        return customerService.getById(customerId);
    }

    public CustomerResponse updateCustomerProfile(Long customerId, UpdateProfileRequest req) {
        return customerService.updateOwnProfile(customerId, req);
    }

    public long countTotalUsers() {
        return customerService.search(null).size() + adminRepository.count();
    }
}
