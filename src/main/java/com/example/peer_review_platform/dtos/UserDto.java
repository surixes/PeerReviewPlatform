package com.example.peer_review_platform.dtos;

import java.time.LocalDateTime;
import java.util.List;

import com.example.peer_review_platform.models.entities.Role;

import lombok.Data;

@Data
public class UserDto {
    private Long id;
    private String email;
    private String username;
    private String fullName;
    private Integer coins;
    private Integer reputation;
    private List<Role> roles;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}