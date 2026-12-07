package com.voteverse.controller;

import com.voteverse.dto.CandidateDTO;
import com.voteverse.dto.VoteRequest;
import com.voteverse.model.Candidate;
import com.voteverse.service.CandidateService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/candidates")
@CrossOrigin(origins = "*")
public class CandidateController {

    private final CandidateService candidateService;

    public CandidateController(CandidateService candidateService) {
        this.candidateService = candidateService;
    }

    @GetMapping
    public ResponseEntity<List<CandidateDTO>> getAllCandidates() {
        return ResponseEntity.ok(candidateService.getAllCandidates());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CandidateDTO> getCandidateById(@PathVariable Long id) {
        return ResponseEntity.ok(candidateService.getCandidateById(id));
    }

    @PostMapping
    public ResponseEntity<CandidateDTO> addCandidate(@RequestBody Candidate candidate) {
        candidateService.addCandidate(candidate);
        CandidateDTO dto = new CandidateDTO();
        dto.setId(candidate.getId());
        dto.setName(candidate.getName());
        dto.setVoteCount(candidate.getVoteCount());
        return ResponseEntity.ok(dto);
    }

    @PostMapping("/vote")
    public ResponseEntity<CandidateDTO> vote(@RequestBody VoteRequest voteRequest) {
        CandidateDTO result = candidateService.voteForCandidate(voteRequest.getCandidateName(), "voter");
        return ResponseEntity.ok(result);
    }
}
