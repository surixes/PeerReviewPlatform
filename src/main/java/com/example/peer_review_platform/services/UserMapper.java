package com.example.peer_review_platform.services;

import org.springframework.stereotype.Component;

import com.example.peer_review_platform.dtos.UserDto;
import com.example.peer_review_platform.dtos.UserRegistrationDto;
import com.example.peer_review_platform.models.entities.User;

@Component
public class UserMapper {

    public UserDto toDto(User user) {
        if (user == null) {
            return null;
        }

        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setEmail(user.getEmail());
        dto.setUsername(user.getUsername());
        dto.setFullName(user.getFullName());
        dto.setCoins(user.getCoins());
        dto.setReputation(user.getReputation());
        dto.setRoles(user.getRoles());
        dto.setCreatedAt(user.getCreatedAt());
        dto.setUpdatedAt(user.getUpdatedAt());
        return dto;
    }

    public User toEntity(UserRegistrationDto dto) {
        if (dto == null) {
            return null;
        }

        User user = new User();
        user.setEmail(dto.getEmail());
        user.setUsername(dto.getUsername());
        user.setFullName(dto.getFirstName());
        return user;
    }
}