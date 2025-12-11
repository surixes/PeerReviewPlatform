package com.example.peer_review_platform.dtos;

import java.util.List;

import com.example.peer_review_platform.models.entities.Role;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileDto {
    private String email;
    private String username;
    private String fullname;
    private Integer coins;
    private List<Role> roles;
}
