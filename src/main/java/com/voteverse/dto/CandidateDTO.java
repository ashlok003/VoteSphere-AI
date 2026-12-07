package com.voteverse.dto;

import lombok.Data;

@Data
public class CandidateDTO {

    private Long id;
    private String name;
    private Integer voteCount;
}
