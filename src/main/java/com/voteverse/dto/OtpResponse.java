package com.voteverse.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OtpResponse {

    private boolean success;
    private String message;
    private String otp; // included for development/testing; remove in production

    public OtpResponse(boolean success, String message) {
        this.success = success;
        this.message = message;
        this.otp = null;
    }
}




