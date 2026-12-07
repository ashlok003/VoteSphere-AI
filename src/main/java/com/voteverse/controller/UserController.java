package com.voteverse.controller;

import com.voteverse.dto.CandidateDTO;
import com.voteverse.dto.UserDTO;
import com.voteverse.service.AuthService;
import com.voteverse.service.CandidateService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/voters")
@CrossOrigin(origins = "*")
public class UserController {

    private final AuthService authService;
    private final CandidateService candidateService;

    public UserController(AuthService authService, CandidateService candidateService) {
        this.authService = authService;
        this.candidateService = candidateService;
    }

    @GetMapping("/profile")
    public ResponseEntity<UserDTO> getProfile(@AuthenticationPrincipal UserDetails userDetails) {
        UserDTO profile = authService.getUserProfile(userDetails.getUsername());
        return ResponseEntity.ok(profile);
    }

    @GetMapping("/candidates")
    public ResponseEntity<List<CandidateDTO>> getAllCandidates() {
        return ResponseEntity.ok(candidateService.getAllCandidates());
    }
}
