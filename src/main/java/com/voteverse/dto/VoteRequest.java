package com.voteverse.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class VoteRequest {

    @NotBlank(message = "Candidate name is required")
    private String candidateName;
}
