package com.vehiclerental.security;

import com.vehiclerental.exception.UnauthorizedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class CurrentUserService {

    public AppUserPrincipal requireCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof AppUserPrincipal principal)) {
            throw new UnauthorizedException("Please log in to continue.");
        }
        return principal;
    }

    public Long requireCustomerId() {
        AppUserPrincipal user = requireCurrentUser();
        if (!"CUSTOMER".equals(user.getRole())) {
            throw new UnauthorizedException("Customer authentication required.");
        }
        return user.getId();
    }

    public Long requireAdminId() {
        AppUserPrincipal user = requireCurrentUser();
        if (!"ADMIN".equals(user.getRole())) {
            throw new UnauthorizedException("Admin authentication required.");
        }
        return user.getId();
    }
}
