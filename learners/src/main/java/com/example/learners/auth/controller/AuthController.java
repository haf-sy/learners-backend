package com.example.learners.auth.controller;

import com.example.learners.auth.dto.*;
import com.example.learners.auth.model.User;
import com.example.learners.auth.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/signup/admin")
    public ResponseEntity<AuthResponse> registerAdmin(@RequestBody RegisterAdminRequest request) {
        return ResponseEntity.ok(authService.registerAdmin(request));
    }

    @PostMapping("/signup/learner")
    public ResponseEntity<?> signupLearner(@RequestBody SignupLearnerRequest request) {
        try {
            authService.registerLearner(request);
            return ResponseEntity.ok("Learner registered successfully!");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            LoginResponse response = authService.login(request);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
        }
    }

    @PostMapping("/verify-email")
    public ResponseEntity<?> verifyEmail(@RequestBody VerifyEmailRequest request) {
        try {
            VerifyEmailResponse response = authService.verifyEmail(request.getToken());
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/resend-verification")
    public ResponseEntity<ResendVerificationResponse> resendVerification(@RequestParam String email) {
        ResendVerificationResponse response = authService.resendVerificationToken(email);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<ForgotPasswordResponse> forgotPassword(
            @RequestBody ForgotPasswordRequest request) {
        ForgotPasswordResponse response = authService.forgotPassword(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/reset-password/{token}")
    public ResponseEntity<?> resetPassword(
            @PathVariable String token,
            @RequestBody ResetPasswordRequest request) {

        return authService.resetPassword(token, request);
    }

    @PutMapping("/change-password")
    public ResponseEntity<?> changePassword(
            @RequestBody ChangePasswordRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        String email = userDetails.getUsername();
        authService.changePassword(email, request);
        return ResponseEntity.ok(new ApiResponse(true, "Password changed successfully"));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request) {

        return ResponseEntity.ok(new ApiResponse(true, "Successfully logged out."));
    }

    @GetMapping("/check-auth")
    public ResponseEntity<?> checkAuth(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Unauthorized");
        }

        String username = authentication.getName();
        return ResponseEntity.ok(new ApiResponse(true, "Authenticated as: " + username));
    }
    @PutMapping("/update")
    public ResponseEntity<?> updateUserProfile(
            @RequestParam(value = "profileImage", required = false) MultipartFile profileImage,
            @RequestParam("contact") String contact,
            @RequestParam("disabled") String disabledStr,
            @RequestParam("location") String location,
            @RequestParam("description") String description,
            Authentication authentication
    ) {
        String email = authentication.getName();

        // Defensive parsing of boolean from String
        boolean disabled;
        if (disabledStr.equalsIgnoreCase("true")) {
            disabled = true;
        } else if (disabledStr.equalsIgnoreCase("false")) {
            disabled = false;
        } else {
            return ResponseEntity.badRequest().body(
                    new ApiResponse(false, "Invalid value for 'disabled'. Must be 'true' or 'false'.")
            );
        }

        User updatedUser = authService.updateProfile(
                email, contact, disabled, location, description, profileImage
        );

        return ResponseEntity.ok(new ApiResponse(true, "User updated successfully", updatedUser));
    }

}






