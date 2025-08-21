package com.example.learners;



import com.example.learners.auth.dto.*;
import com.example.learners.auth.model.Role;
import com.example.learners.auth.model.User;
import com.example.learners.auth.repository.UserRepository;
import com.example.learners.auth.service.AuthService;
import com.example.learners.shared.email.EmailService;
import com.example.learners.shared.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private AuthService authService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void registerAdmin_success() {
        RegisterAdminRequest request = new RegisterAdminRequest();
        request.setFirstName("John");
        request.setLastName("Doe");
        request.setEmail("john@example.com");
        request.setPassword("password");
        request.setConfirmPassword("password");
        request.setContact("1234567890");

        when(userRepository.existsByEmail("john@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password")).thenReturn("encodedPassword");

        AuthResponse response = authService.registerAdmin(request);

        assertEquals("Admin registered successfully. Please verify your email.", response.getMessage());
        verify(userRepository, times(1)).save(any(User.class));
        verify(emailService, times(1)).sendEmail(eq("john@example.com"), anyString(), anyString());
    }

    @Test
    void registerAdmin_emailExists() {
        RegisterAdminRequest request = new RegisterAdminRequest();
        request.setEmail("john@example.com");

        when(userRepository.existsByEmail("john@example.com")).thenReturn(true);

        AuthResponse response = authService.registerAdmin(request);

        assertEquals("Email already in use", response.getMessage());
        verify(userRepository, never()).save(any());
        verify(emailService, never()).sendEmail(anyString(), anyString(), anyString());
    }

    @Test
    void registerLearner_success() {
        SignupLearnerRequest request = new SignupLearnerRequest();
        request.setFirstName("Alice");
        request.setLastName("Smith");
        request.setEmail("alice@example.com");
        request.setPassword("pass123");
        request.setConfirmPassword("pass123");

        when(userRepository.findByEmail("alice@example.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("pass123")).thenReturn("encodedPass");

        authService.registerLearner(request);

        verify(userRepository, times(1)).save(any(User.class));
        verify(emailService, times(1)).sendEmail(eq("alice@example.com"), anyString(), anyString());
    }

    @Test
    void login_success() {
        LoginRequest request = new LoginRequest();
        request.setEmail("user@example.com");
        request.setPassword("password");

        User user = new User();
        user.setEmail("user@example.com");
        user.setPassword("encodedPassword");
        user.setRole(Role.LEARNER);

        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password", "encodedPassword")).thenReturn(true);
        when(jwtService.generateToken(user)).thenReturn("token123");

        LoginResponse response = authService.login(request);

        assertEquals("token123", response.getToken());
        assertEquals("LEARNER", response.getRole());
        assertEquals("user@example.com", response.getEmail());
    }

    @Test
    void verifyEmail_success() {
        User user = new User();
        user.setVerificationToken("token123");
        user.setEmailVerified(false);

        when(userRepository.findByVerificationToken("token123")).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenReturn(user);

        VerifyEmailResponse response = authService.verifyEmail("token123");

        assertTrue(response.isSuccess());
        assertEquals("Email verified successfully", response.getMessage());
        assertTrue(user.isEmailVerified());
        assertNull(user.getVerificationToken());
    }

    @Test
    void resendVerificationToken_success() {
        User user = new User();
        user.setEmail("user@example.com");
        user.setEmailVerified(false);
        user.setFirstName("John");

        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenReturn(user);

        ResendVerificationResponse response = authService.resendVerificationToken("user@example.com");

        assertTrue(response.isSuccess());
        assertEquals("Verification email sent", response.getMessage());
        verify(emailService, times(1)).sendEmail(eq("user@example.com"), anyString(), anyString());
    }

    @Test
    void forgotPassword_success() {
        ForgotPasswordRequest request = new ForgotPasswordRequest();
        request.setEmail("user@example.com");
        request.setBaseResetURL("http://reset.com");

        User user = new User();
        user.setEmail("user@example.com");
        user.setFirstName("John");

        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenReturn(user);

        ForgotPasswordResponse response = authService.forgotPassword(request);

        assertTrue(response.isSuccess());
        assertEquals("Password reset email sent.", response.getMessage());
        verify(emailService, times(1)).sendEmail(eq("user@example.com"), anyString(), anyString());
    }

    @Test
    void changePassword_success() {
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setPassword("newPass");
        request.setConfirmPassword("newPass");

        User user = new User();
        user.setEmail("user@example.com");

        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.encode("newPass")).thenReturn("encodedNewPass");

        authService.changePassword("user@example.com", request);

        assertEquals("encodedNewPass", user.getPassword());
        verify(userRepository, times(1)).save(user);
    }

    @Test
    void updateProfile_withImage_success() {
        MultipartFile file = mock(MultipartFile.class);
        when(file.isEmpty()).thenReturn(false);
        when(file.getOriginalFilename()).thenReturn("profile.png");

        User user = new User();
        user.setEmail("user@example.com");

        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenReturn(user);

        User updated = authService.updateProfile("user@example.com", "123456789", false, "Accra", "Bio", file);

        assertEquals("123456789", updated.getContact());
        assertEquals("Accra", updated.getLocation());
        assertEquals("Bio", updated.getDescription());
        assertEquals("profile.png", updated.getProfileImageUrl());
    }
}
