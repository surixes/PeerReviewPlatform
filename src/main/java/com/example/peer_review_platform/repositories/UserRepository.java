package com.example.peer_review_platform.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.peer_review_platform.models.entities.Role;
import com.example.peer_review_platform.models.entities.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    Optional<User> findByUsername(String username);

    User findUserById(Long userId);

    @Query("SELECT u FROM User u WHERE u.username = :username")
    User findUserByUsername(@Param("username") String username);

    boolean existsByEmail(String email);

    List<User> findByIdIn(List<Long> ids);

    Role findRoleByEmail(String email);

    @Query("SELECT u.coins FROM User u WHERE u.id = :userId")
    Optional<Long> findCoinBalanceById(Long userId);

    List<User> findByCoinsLessThan(Integer threshold);

    @Query("SELECT DISTINCT u FROM User u " +
            "JOIN CourseMembership cm ON cm.user = u " +
            "WHERE cm.course.id = :courseId " +
            "AND u.id != :excludeUserId " +
            "AND cm.role = 0 " +
            "ORDER BY u.fullName")
    List<User> findStudentsByCourseIdExcludingUser(@Param("courseId") Long courseId,
            @Param("excludeUserId") Long excludeUserId);

    @Query("SELECT u FROM User u " +
            "WHERE (LOWER(u.username) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
            "OR LOWER(u.email) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
            "OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
            "ORDER BY u.fullName ASC")
    List<User> searchStudents(@Param("searchTerm") String searchTerm);
}