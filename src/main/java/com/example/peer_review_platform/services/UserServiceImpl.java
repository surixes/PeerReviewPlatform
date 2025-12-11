package com.example.peer_review_platform.services;

import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.peer_review_platform.dtos.UserDto;
import com.example.peer_review_platform.dtos.UserProfileDto;
import com.example.peer_review_platform.models.entities.User;
import com.example.peer_review_platform.repositories.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Override
    @Transactional(readOnly = true)
    public UserDto getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .map(userMapper::toDto)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "User with username " + username + " not found"));
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileDto getUserDataForProfilePage(Long userId) {
        User user = userRepository.findUserById(userId);
        UserProfileDto dto = new UserProfileDto();
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setFullname(user.getFullName());
        dto.setCoins(user.getCoins());
        dto.setRoles(user.getRoles());
        return dto;
    }
}
