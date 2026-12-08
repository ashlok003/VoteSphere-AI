package com.voteverse.controller;

import com.voteverse.dto.AuthRequest;
import com.voteverse.dto.AuthResponse;
import com.voteverse.dto.OtpRequest;
import com.voteverse.dto.OtpResponse;
import com.voteverse.dto.OtpVerifyRequest;
import com.voteverse.dto.PhoneSignupRequest;
import com.voteverse.dto.UserRegistrationRequest;
import com.voteverse.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody UserRegistrationRequest request) {
        AuthResponse response = authService.register(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Send a 6-digit OTP to the given phone number.
     */
    @PostMapping("/otp/send")
    public ResponseEntity<OtpResponse> sendOtp(@Valid @RequestBody OtpRequest request) {
        OtpResponse response = authService.sendOtp(request.getPhone());
        return ResponseEntity.ok(response);
    }

    /**
     * Verify a 6-digit OTP for the given phone number.
     */
    @PostMapping("/otp/verify")
    public ResponseEntity<OtpResponse> verifyOtp(@Valid @RequestBody OtpVerifyRequest request) {
        OtpResponse response = authService.verifyOtp(request.getPhone(), request.getOtp());
        return ResponseEntity.ok(response);
    }

    /**
     * Sign up a new user using phone OTP verification.
     */
    @PostMapping("/signup/phone")
    public ResponseEntity<AuthResponse> signupWithPhoneOtp(@Valid @RequestBody PhoneSignupRequest request) {
        AuthResponse response = authService.signupWithPhoneOtp(request);
        return ResponseEntity.ok(response);
    }
}
