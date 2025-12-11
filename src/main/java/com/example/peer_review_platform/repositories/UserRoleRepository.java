package com.example.peer_review_platform.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.peer_review_platform.models.entities.Role;
import com.example.peer_review_platform.models.enums.UserRoles;

import java.util.Optional;

@Repository
public interface UserRoleRepository extends JpaRepository<Role, Long> {
    
    Optional<Role> findRoleByName(UserRoles role);
}
