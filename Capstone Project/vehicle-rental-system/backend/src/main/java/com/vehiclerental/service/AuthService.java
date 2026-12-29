package com.vehiclerental.service;

import com.vehiclerental.dto.AuthDtos.*;
import com.vehiclerental.entity.Admin;
import com.vehiclerental.entity.Customer;
import com.vehiclerental.entity.enums.VerificationStatus;
import com.vehiclerental.exception.BadRequestException;
import com.vehiclerental.exception.ConflictException;
import com.vehiclerental.exception.UnauthorizedException;
import com.vehiclerental.repository.AdminRepository;
import com.vehiclerental.repository.CustomerRepository;
import com.vehiclerental.security.AppUserDetailsService;
import com.vehiclerental.security.AppUserPrincipal;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AuthService {

    private final AdminRepository adminRepository;
    private final CustomerRepository customerRepository;
    private final AppUserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;
    private final SecurityContextRepository securityContextRepository;
    private final NotificationService notificationService;

    @Value("${app.admin.allow-public-registration:true}")
    private boolean allowPublicAdminRegistration;

    public AuthService(AdminRepository adminRepository,
                       CustomerRepository customerRepository,
                       AppUserDetailsService userDetailsService,
                       PasswordEncoder passwordEncoder,
                       SecurityContextRepository securityContextRepository,
                       NotificationService notificationService) {
        this.adminRepository = adminRepository;
        this.customerRepository = customerRepository;
        this.userDetailsService = userDetailsService;
        this.passwordEncoder = passwordEncoder;
        this.securityContextRepository = securityContextRepository;
        this.notificationService = notificationService;
    }

    public AuthUserResponse login(LoginRequest req, HttpServletRequest request, HttpServletResponse response) {
        AppUserPrincipal principal;
        try {
            principal = (AppUserPrincipal) userDetailsService.loadUserByUsername(req.getIdentifier());
        } catch (UsernameNotFoundException ex) {
            throw new UnauthorizedException("Invalid email/username or password.");
        }

        if (!principal.isEnabled()) {
            throw new DisabledException("Account is disabled.");
        }
        if (!passwordEncoder.matches(req.getPassword(), principal.getPassword())) {
            throw new UnauthorizedException("Invalid email/username or password.");
        }
        if (req.getExpectedRole() != null && !req.getExpectedRole().isBlank()
                && !principal.getRole().equalsIgnoreCase(req.getExpectedRole().trim())) {
            throw new UnauthorizedException("This account does not have " + req.getExpectedRole().toUpperCase() + " access.");
        }

        // Persist authentication in HttpSession
        request.getSession(true);
        Authentication auth = new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);

        return toAuthResponse(principal);
    }

    @Transactional
    public AuthUserResponse register(RegisterRequest req, HttpServletRequest request, HttpServletResponse response) {
        String email = req.getEmail().trim().toLowerCase();
        if (customerRepository.existsByEmailIgnoreCase(email) || adminRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("An account with this email already exists.");
        }
        String license = trimToNull(req.getDrivingLicenseNumber());
        if (license != null && customerRepository.existsByDrivingLicenseNumberIgnoreCase(license)) {
            throw new ConflictException("This driving license number is already registered.");
        }

        Customer c = new Customer();
        c.setFullName(req.getFullName().trim());
        c.setEmail(email);
        c.setPasswordHash(passwordEncoder.encode(req.getPassword()));
        c.setPhone(req.getPhone().trim());
        c.setAddress(trimToNull(req.getAddress()));
        c.setDateOfBirth(req.getDateOfBirth());
        c.setDrivingLicenseNumber(license);
        c.setLicenseExpiryDate(req.getLicenseExpiryDate());
        c.setIdProofType(trimToNull(req.getIdProofType()));
        c.setIdProofNumber(trimToNull(req.getIdProofNumber()));
        c.setVerificationStatus(VerificationStatus.PENDING);
        c.setActive(true);
        c = customerRepository.save(c);
        notificationService.notifyCustomer(
                c.getId(),
                "Welcome to Gamyra!",
                "Your account is ready. Browse 113+ vehicles across 9 categories and use WELCOME15 for 15% off your first ride!",
                "WELCOME",
                null
        );

        AppUserPrincipal principal = new AppUserPrincipal(
                c.getId(), c.getEmail(), c.getEmail(), c.getFullName(),
                c.getPasswordHash(), "CUSTOMER", c.isActive()
        );
        request.getSession(true);
        Authentication auth = new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);

        return toAuthResponse(principal);
    }

    @Transactional
    public AuthUserResponse registerAdmin(AdminRegisterRequest req, HttpServletRequest request, HttpServletResponse response) {
        if (!allowPublicAdminRegistration) {
            throw new UnauthorizedException("Public admin registration is disabled. Ask an existing admin to create your account.");
        }
        Admin admin = createAdminEntity(req);

        AppUserPrincipal principal = new AppUserPrincipal(
                admin.getId(), admin.getEmail(), admin.getUsername(), admin.getFullName(),
                admin.getPasswordHash(), "ADMIN", admin.isActive()
        );
        request.getSession(true);
        Authentication auth = new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);

        return toAuthResponse(principal);
    }

    @Transactional
    public AdminResponse adminCreateAdmin(AdminRegisterRequest req) {
        return toAdminResponse(createAdminEntity(req));
    }

    public List<AdminResponse> getAllAdmins() {
        return adminRepository.findAll().stream()
                .map(this::toAdminResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public AdminResponse updateAdminActiveStatus(Long targetId, Long currentAdminId, boolean active) {
        if (targetId.equals(currentAdminId) && !active) {
            throw new BadRequestException("You cannot disable your own currently logged-in admin account.");
        }
        Admin admin = adminRepository.findById(targetId)
                .orElseThrow(() -> new BadRequestException("Admin account not found."));
        admin.setActive(active);
        return toAdminResponse(adminRepository.save(admin));
    }

    @Transactional
    public void deleteAdmin(Long targetId, Long currentAdminId) {
        if (targetId.equals(currentAdminId)) {
            throw new BadRequestException("You cannot delete your own currently logged-in admin account.");
        }
        Admin admin = adminRepository.findById(targetId)
                .orElseThrow(() -> new BadRequestException("Admin account not found."));
        if (adminRepository.count() <= 1) {
            throw new BadRequestException("Cannot delete the last remaining admin account.");
        }
        adminRepository.delete(admin);
    }

    private Admin createAdminEntity(AdminRegisterRequest req) {
        String username = req.getUsername().trim();
        String email = req.getEmail().trim().toLowerCase();
        if (adminRepository.existsByUsernameIgnoreCase(username)) {
            throw new ConflictException("Admin username '" + username + "' is already taken.");
        }
        if (adminRepository.existsByEmailIgnoreCase(email) || customerRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("An account with email '" + email + "' already exists.");
        }
        Admin admin = new Admin();
        admin.setUsername(username);
        admin.setEmail(email);
        admin.setFullName(req.getFullName().trim());
        admin.setPhone(trimToNull(req.getPhone()));
        admin.setPasswordHash(passwordEncoder.encode(req.getPassword()));
        admin.setRole("ADMIN");
        admin.setActive(true);
        return adminRepository.save(admin);
    }

    private AdminResponse toAdminResponse(Admin a) {
        AdminResponse r = new AdminResponse();
        r.setId(a.getId());
        r.setUsername(a.getUsername());
        r.setEmail(a.getEmail());
        r.setFullName(a.getFullName());
        r.setPhone(a.getPhone());
        r.setRole(a.getRole());
        r.setActive(a.isActive());
        r.setCreatedAt(a.getCreatedAt());
        return r;
    }

    public AuthUserResponse getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof AppUserPrincipal principal)) {
            return null;
        }
        return toAuthResponse(principal);
    }

    @Transactional
    public void changePassword(AppUserPrincipal principal, ChangePasswordRequest req) {
        if ("ADMIN".equals(principal.getRole())) {
            Admin admin = adminRepository.findById(principal.getId())
                    .orElseThrow(() -> new UnauthorizedException("Admin account not found."));
            if (!passwordEncoder.matches(req.getCurrentPassword(), admin.getPasswordHash())) {
                throw new BadRequestException("Current password is incorrect.");
            }
            admin.setPasswordHash(passwordEncoder.encode(req.getNewPassword()));
            adminRepository.save(admin);
        } else {
            Customer customer = customerRepository.findById(principal.getId())
                    .orElseThrow(() -> new UnauthorizedException("Customer account not found."));
            if (!passwordEncoder.matches(req.getCurrentPassword(), customer.getPasswordHash())) {
                throw new BadRequestException("Current password is incorrect.");
            }
            customer.setPasswordHash(passwordEncoder.encode(req.getNewPassword()));
            customerRepository.save(customer);
        }
    }

    private AuthUserResponse toAuthResponse(AppUserPrincipal p) {
        String verStatus = null;
        if ("CUSTOMER".equals(p.getRole())) {
            verStatus = customerRepository.findById(p.getId())
                    .map(c -> c.getVerificationStatus().name())
                    .orElse(null);
        }
        return new AuthUserResponse(p.getId(), p.getFullName(), p.getEmail(),
                p.getDisplayUsername(), p.getRole(), verStatus);
    }

    private String trimToNull(String val) {
        if (val == null) return null;
        String t = val.trim();
        return t.isEmpty() ? null : t;
    }
}
