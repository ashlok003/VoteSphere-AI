package com.voteverse.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "users", uniqueConstraints = {
        @UniqueConstraint(columnNames = "email"),
        @UniqueConstraint(columnNames = "phone_number")
})
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String password;

    @Column(name = "phone_number")
    private String phone;

    @Column(name = "voting_status")
    private String votingStatus;

    @Column(nullable = false)
    private String role;

    @Column(name = "otp_code")
    private String otpCode;

    @Column(name = "otp_expiry_time")
    private LocalDateTime otpExpiryTime;

    @Column(name = "phone_verified")
    private Boolean phoneVerified = false;

    @Column(name = "auth_provider")
    private String authProvider = "EMAIL";

    public User(String email, String name, String password, String phone, String votingStatus, String role) {
        this.email = email;
        this.name = name;
        this.password = password;
        this.phone = phone;
        this.votingStatus = votingStatus;
        this.role = role;
    }
}
