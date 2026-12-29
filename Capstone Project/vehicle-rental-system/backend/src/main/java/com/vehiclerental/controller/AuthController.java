package com.vehiclerental.controller;

import com.vehiclerental.dto.AuthDtos.*;
import com.vehiclerental.security.AppUserPrincipal;
import com.vehiclerental.security.CurrentUserService;
import com.vehiclerental.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final CurrentUserService currentUserService;

    public AuthController(AuthService authService, CurrentUserService currentUserService) {
        this.authService = authService;
        this.currentUserService = currentUserService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthUserResponse> login(@Valid @RequestBody LoginRequest req,
                                                  HttpServletRequest request,
                                                  HttpServletResponse response) {
        return ResponseEntity.ok(authService.login(req, request, response));
    }

    @PostMapping("/register")
    public ResponseEntity<AuthUserResponse> register(@Valid @RequestBody RegisterRequest req,
                                                     HttpServletRequest request,
                                                     HttpServletResponse response) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(req, request, response));
    }

    @PostMapping("/register-admin")
    public ResponseEntity<AuthUserResponse> registerAdmin(@Valid @RequestBody AdminRegisterRequest req,
                                                          HttpServletRequest request,
                                                          HttpServletResponse response) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registerAdmin(req, request, response));
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        SecurityContextHolder.clearContext();
        return ResponseEntity.ok(Map.of("message", "Logged out successfully."));
    }

    @GetMapping("/me")
    public ResponseEntity<?> me() {
        AuthUserResponse user = authService.getCurrentUser();
        if (user == null) {
            return ResponseEntity.ok(Map.of("authenticated", false));
        }
        return ResponseEntity.ok(Map.of(
                "authenticated", true,
                "user", user
        ));
    }

    @PostMapping("/change-password")
    public ResponseEntity<Map<String, String>> changePassword(@Valid @RequestBody ChangePasswordRequest req) {
        AppUserPrincipal principal = currentUserService.requireCurrentUser();
        authService.changePassword(principal, req);
        return ResponseEntity.ok(Map.of("message", "Password updated successfully."));
    }
}
