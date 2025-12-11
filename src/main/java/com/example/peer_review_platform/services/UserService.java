package com.example.peer_review_platform.services;

import com.example.peer_review_platform.dtos.UserDto;
import com.example.peer_review_platform.dtos.UserProfileDto;

public interface UserService {
    UserDto getUserByUsername(String username);

    UserProfileDto getUserDataForProfilePage(Long userId);
}
