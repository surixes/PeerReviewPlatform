package com.example.peer_review_platform.services;

import com.example.peer_review_platform.dtos.UserRegistrationDto;
import com.example.peer_review_platform.models.entities.User;

public interface AuthService {
    void register(UserRegistrationDto registrationDTO);

    User getUserByEmail(String email);

    User getUserByUsername(String username);

}