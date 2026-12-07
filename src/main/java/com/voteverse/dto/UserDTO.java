package com.voteverse.dto;

import lombok.Data;

@Data
public class UserDTO {

    private Long id;
    private String email;
    private String name;
    private String phone;
    private String votingStatus;
    private String role;
}
