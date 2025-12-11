package com.example.peer_review_platform.services;

import java.util.ArrayList;
import java.util.List;

import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.peer_review_platform.dtos.UserRegistrationDto;
import com.example.peer_review_platform.models.entities.Role;
import com.example.peer_review_platform.models.entities.User;
import com.example.peer_review_platform.models.enums.UserRoles;
import com.example.peer_review_platform.repositories.UserRepository;
import com.example.peer_review_platform.repositories.UserRoleRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import com.example.peer_review_platform.models.exceptions.PasswordsDoNotMatch;
import com.example.peer_review_platform.models.exceptions.EmailAlreadyExistsException;
import com.example.peer_review_platform.models.exceptions.UsernameAlreadyExistsException;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserRoleRepository userRoleRepository;

    @Override
    @Transactional
    public void register(UserRegistrationDto registrationDTO) {
        if (!registrationDTO.getPassword().equals(registrationDTO.getConfirmPassword())) {
            throw new PasswordsDoNotMatch("Пароли не совпадают");
        }

        if (userRepository.findByEmail(registrationDTO.getEmail()).isPresent()) {
            throw new EmailAlreadyExistsException("Почта уже используется");
        }

        if (userRepository.findByUsername(registrationDTO.getUsername()).isPresent()) {
            throw new UsernameAlreadyExistsException("Имя пользователя уже занято");
        }

        String role = registrationDTO.getRole().toUpperCase();

        UserRoles userRoleEnum = UserRoles.valueOf(role);
        Role roleEntity = userRoleRepository.findRoleByName(userRoleEnum)
                .orElseThrow(() -> new IllegalArgumentException("Роль не найдена: " + role));
        List<Role> userRoles = new ArrayList<>();
        userRoles.add(roleEntity);

        String fullName = buildFullName(
                registrationDTO.getLastName(),
                registrationDTO.getFirstName(),
                registrationDTO.getMiddleName());

        User user = new User(
                registrationDTO.getEmail(),
                passwordEncoder.encode(registrationDTO.getPassword()),
                registrationDTO.getUsername(),
                fullName,
                3,
                0,
                userRoles);

        userRepository.save(user);
    }

    @Override
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(
                email)
                .orElseThrow(() -> new UsernameNotFoundException(email + " was not found!"));
    }

    @Override
    public User getUserByUsername(String username) {
        return userRepository.findByUsername(
                username)
                .orElseThrow(() -> new UsernameNotFoundException(username + " was not found!"));
    }

    private String buildFullName(String lastName, String firstName, String middleName) {
        StringBuilder fullName = new StringBuilder();

        if (lastName != null && !lastName.trim().isEmpty()) {
            fullName.append(lastName.trim());
        }

        if (firstName != null && !firstName.trim().isEmpty()) {
            if (fullName.length() > 0) {
                fullName.append(" ");
            }
            fullName.append(firstName.trim());
        }

        if (middleName != null && !middleName.trim().isEmpty()) {
            if (fullName.length() > 0) {
                fullName.append(" ");
            }
            fullName.append(middleName.trim());
        }

        return fullName.toString();
    }

}
