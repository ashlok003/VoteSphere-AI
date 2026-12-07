package com.voteverse.service;

import com.voteverse.dto.CandidateDTO;
import com.voteverse.model.Candidate;
import com.voteverse.repository.CandidateRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CandidateService {

    private final CandidateRepository candidateRepository;

    public CandidateService(CandidateRepository candidateRepository) {
        this.candidateRepository = candidateRepository;
    }

    public List<CandidateDTO> getAllCandidates() {
        return candidateRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public CandidateDTO getCandidateById(Long id) {
        Candidate candidate = candidateRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Candidate not found with id: " + id));
        return convertToDTO(candidate);
    }

    public CandidateDTO voteForCandidate(String candidateName, String voterEmail) {
        Candidate candidate = candidateRepository.findByName(candidateName)
                .orElseThrow(() -> new RuntimeException("Candidate not found: " + candidateName));
        candidate.setVoteCount(candidate.getVoteCount() + 1);
        candidateRepository.save(candidate);
        return convertToDTO(candidate);
    }

    public void addCandidate(Candidate candidate) {
        candidateRepository.save(candidate);
    }

    private CandidateDTO convertToDTO(Candidate candidate) {
        CandidateDTO dto = new CandidateDTO();
        dto.setId(candidate.getId());
        dto.setName(candidate.getName());
        dto.setVoteCount(candidate.getVoteCount());
        return dto;
    }
}
