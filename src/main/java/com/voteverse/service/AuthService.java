package com.voteverse.service;

import com.voteverse.dto.AuthRequest;
import com.voteverse.dto.AuthResponse;
import com.voteverse.dto.OtpResponse;
import com.voteverse.dto.PhoneSignupRequest;
import com.voteverse.dto.UserRegistrationRequest;
import com.voteverse.dto.UserDTO;
import com.voteverse.model.User;
import com.voteverse.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Value("${otp.expiration:300000}")
    private long otpExpiration;

    private final Map<String, OtpData> otpStorage = new ConcurrentHashMap<>();

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    /**
     * Generates a 6-digit OTP and stores it for the given phone number.
     * In production, replace the otp return with an actual SMS provider integration.
     */
    public OtpResponse sendOtp(String phone) {
        String otp = String.format("%06d", new Random().nextInt(999999));
        otpStorage.put(phone, new OtpData(otp, System.currentTimeMillis() + otpExpiration));
        return new OtpResponse(true, "OTP sent successfully to " + phone, otp);
    }

    /**
     * Verifies the 6-digit OTP for the given phone number.
     */
    public OtpResponse verifyOtp(String phone, String otp) {
        OtpData otpData = otpStorage.get(phone);
        if (otpData == null) {
            return new OtpResponse(false, "No OTP found for this phone number. Please request a new OTP.");
        }
        if (System.currentTimeMillis() > otpData.expiryTime) {
            otpStorage.remove(phone);
            return new OtpResponse(false, "OTP has expired. Please request a new OTP.");
        }
        if (!otpData.code.equals(otp)) {
            return new OtpResponse(false, "Invalid OTP. Please try again.");
        }
        otpStorage.remove(phone);
        return new OtpResponse(true, "OTP verified successfully");
    }

    /**
     * Signs up a new user using phone OTP verification.
     */
    public AuthResponse signupWithPhoneOtp(PhoneSignupRequest request) {
        OtpResponse otpResponse = verifyOtp(request.getPhone(), request.getOtp());
        if (!otpResponse.isSuccess()) {
            return new AuthResponse(null, request.getPhone(), null, otpResponse.getMessage());
        }

        if (userRepository.existsByPhone(request.getPhone())) {
            return new AuthResponse(null, request.getPhone(), null, "Phone number already registered");
        }

        if (request.getEmail() != null && userRepository.existsByEmail(request.getEmail())) {
            return new AuthResponse(null, request.getPhone(), null, "Email already registered");
        }

        User user = new User();
        user.setPhone(request.getPhone());
        user.setName(request.getName());
        user.setEmail(request.getEmail() != null ? request.getEmail() : "");
        user.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));
        user.setVotingStatus("Not Voted");
        user.setRole("ROLE_USER");
        user.setPhoneVerified(true);
        user.setAuthProvider("PHONE");

        userRepository.save(user);

        String token = jwtService.generateToken(request.getPhone(), "ROLE_USER", "PHONE_OTP");
        return new AuthResponse(token, request.getPhone(), "ROLE_USER", "Registration successful");
    }

    private static class OtpData {
        final String code;
        final long expiryTime;

        OtpData(String code, long expiryTime) {
            this.code = code;
            this.expiryTime = expiryTime;
        }
    }

    public AuthResponse register(UserRegistrationRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            return new AuthResponse(null, request.getEmail(), null,
                    "Email already registered");
        }

        User user = new User();
        user.setEmail(request.getEmail());
        user.setName(request.getName());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setPhone(request.getPhone());
        user.setVotingStatus("Not Voted");
        user.setRole("ROLE_USER");

        userRepository.save(user);

        UserDetails userDetails = org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPassword())
                .authorities("ROLE_USER")
                .build();

        String token = jwtService.generateToken(userDetails);
        return new AuthResponse(token, user.getEmail(), "ROLE_USER", "Registration successful");
    }

    public AuthResponse login(AuthRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        UserDetails userDetails = org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPassword())
                .authorities(user.getRole())
                .build();

        String token = jwtService.generateToken(userDetails);
        return new AuthResponse(token, user.getEmail(), user.getRole(), "Login successful");
    }

    public UserDTO getUserProfile(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setEmail(user.getEmail());
        dto.setName(user.getName());
        dto.setPhone(user.getPhone());
        dto.setVotingStatus(user.getVotingStatus());
        dto.setRole(user.getRole());
        return dto;
    }
}
