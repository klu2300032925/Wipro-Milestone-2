package com.vehiclerental.security;

import com.vehiclerental.entity.Admin;
import com.vehiclerental.entity.Customer;
import com.vehiclerental.repository.AdminRepository;
import com.vehiclerental.repository.CustomerRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AppUserDetailsService implements UserDetailsService {

    private final AdminRepository adminRepository;
    private final CustomerRepository customerRepository;

    public AppUserDetailsService(AdminRepository adminRepository, CustomerRepository customerRepository) {
        this.adminRepository = adminRepository;
        this.customerRepository = customerRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String identifier) throws UsernameNotFoundException {
        String key = identifier == null ? "" : identifier.trim();

        Optional<Admin> admin = adminRepository.findByEmailIgnoreCase(key)
                .or(() -> adminRepository.findByUsernameIgnoreCase(key));
        if (admin.isPresent()) {
            Admin a = admin.get();
            return new AppUserPrincipal(a.getId(), a.getEmail(), a.getUsername(),
                    a.getFullName(), a.getPasswordHash(), "ADMIN", a.isActive());
        }

        Optional<Customer> customer = customerRepository.findByEmailIgnoreCase(key);
        if (customer.isPresent()) {
            Customer c = customer.get();
            return new AppUserPrincipal(c.getId(), c.getEmail(), c.getEmail(),
                    c.getFullName(), c.getPasswordHash(), "CUSTOMER", c.isActive());
        }

        throw new UsernameNotFoundException("No account found for: " + key);
    }
}
