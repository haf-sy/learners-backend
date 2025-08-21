package com.example.learners.auth.service;

import com.example.learners.auth.dto.*;
import com.example.learners.auth.model.Role;
import com.example.learners.auth.model.User;
import com.example.learners.auth.repository.UserRepository;
import com.example.learners.shared.email.EmailService;
import com.example.learners.shared.security.JwtService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final EmailService emailService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService, EmailService emailService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.emailService = emailService;
    }

    public AuthResponse registerAdmin(RegisterAdminRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            return new AuthResponse("Email already in use");
        }

        if (!request.getPassword().equals(request.getConfirmPassword())) {
            return new AuthResponse("Passwords do not match");
        }

        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.ADMIN);
        user.setContact(request.getContact());
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        user.setDisabled(false);
        user.setEmailVerified(false);

        String verificationToken = generateVerificationToken();
        user.setVerificationToken(verificationToken);

        userRepository.save(user);

        //  Send verification email
        String verificationLink = "http://your-app.com/verify-email/" + verificationToken;
        String subject = "Verify your email";
        String body = "Hello " + user.getFirstName() + ",\n\nPlease verify your email by clicking the link below:\n"
                + verificationLink;

        emailService.sendEmail(user.getEmail(), subject, body);

        return new AuthResponse("Admin registered successfully. Please verify your email.");
    }

    public void registerLearner(SignupLearnerRequest request) {
        Optional<User> existingUser = userRepository.findByEmail(request.getEmail());
        if (existingUser.isPresent()) {
            throw new RuntimeException("Email already in use.");
        }

        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new RuntimeException("Passwords do not match.");
        }

        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.LEARNER);
        user.setEmailVerified(false);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        String verificationToken = generateVerificationToken();
        user.setVerificationToken(verificationToken);

        userRepository.save(user);

        // Send verification email
        String verificationLink = "http://your-app.com/verify-email/" + verificationToken;
        String subject = "Verify your email";
        String body = "Hello " + user.getFirstName() + ",\n\nPlease verify your email by clicking the link below:\n"
                + verificationLink;

        emailService.sendEmail(user.getEmail(), subject, body);
    }

    public LoginResponse login(LoginRequest request) {
        // Check if user exists
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid email or password"));

        // Verify password
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid email or password");
        }

        //  Check if email is verified
        //if (!user.isEmailVerified()) {
            //throw new RuntimeException("Email is not verified.");
        //}


        // Generate token
        String token = jwtService.generateToken(user);

        return new LoginResponse(token, user.getRole().name(), user.getEmail());
    }
    private String generateVerificationToken() {
        int token = new Random().nextInt(900000) + 100000; // Generates a 6-digit number
        return String.valueOf(token);
    }
    public VerifyEmailResponse verifyEmail(String token) {
        Optional<User> optionalUser = userRepository.findByVerificationToken(token);
        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            user.setEmailVerified(true);
            user.setVerificationToken(null); // clear token
            user.setUpdatedAt(LocalDateTime.now());
            userRepository.save(user);

            return new VerifyEmailResponse(true, "Email verified successfully", user);
        }

        throw new RuntimeException("Invalid or expired token.");
    }
    public ResendVerificationResponse resendVerificationToken(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.isEmailVerified()) {
            throw new RuntimeException("Email is already verified.");
        }

        String newToken = generateVerificationToken();
        user.setVerificationToken(newToken);
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);

        String subject = "Your New Verification Code";
        String message = "Hi " + user.getFirstName() + ",\n\nYour verification code is: " + newToken;

        emailService.sendEmail(user.getEmail(), subject, message);

        return new ResendVerificationResponse(true, "Verification email sent");
    }


    public ForgotPasswordResponse forgotPassword(ForgotPasswordRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        String resetToken = UUID.randomUUID().toString();
        user.setResetToken(resetToken);
        user.setResetTokenExpiry(LocalDateTime.now().plusMinutes(30));

        userRepository.save(user);

        String resetLink = request.getBaseResetURL() + "/" + resetToken;
        String subject = "Password Reset Request";
        String body = "Hello " + user.getFirstName() + ",\n\nUse the following link to reset your password. This link expires in 30 minutes:\n"
                + resetLink;

        emailService.sendEmail(user.getEmail(), subject, body);

        return new ForgotPasswordResponse(true, "Password reset email sent.");
    }

    public ResponseEntity<?> resetPassword(String token, ResetPasswordRequest request) {
        User user = userRepository.findByResetToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid or expired token"));

        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new RuntimeException("Passwords do not match");
        }

        // Hash the new password
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setResetToken(null); // clear reset token
        user.setUpdatedAt(LocalDateTime.now());

        userRepository.save(user);

        return ResponseEntity.ok(new ApiResponse(true, "Password successfully reset"));
    }
    public void changePassword(String email, ChangePasswordRequest request) {
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match");
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setUpdatedAt(LocalDateTime.now());

        userRepository.save(user);
    }
    public User updateProfile(String email, String contact, boolean disabled, String location, String description, MultipartFile profileImage) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        user.setContact(contact);
        user.setDisabled(disabled);
        user.setLocation(location);
        user.setDescription(description);

        if (profileImage != null && !profileImage.isEmpty()) {

            user.setProfileImageUrl(profileImage.getOriginalFilename());
        }

        return userRepository.save(user);
    }





}

