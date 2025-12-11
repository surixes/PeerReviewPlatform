package com.example.peer_review_platform.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.peer_review_platform.models.entities.Review;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    @Query("SELECT r FROM Review r " +
            "LEFT JOIN FETCH r.submission s " +
            "LEFT JOIN FETCH s.author " +
            "WHERE r.reviewer.id = :userId AND r.isActive = true AND r.isCompleted = false")
    Review findActiveReviewByUserId(@Param("userId") Long userId);

    @Query("SELECT r FROM Review r " +
            "JOIN r.submission s " +
            "WHERE s.author.id = :userId " +
            "AND r.isCompleted = false " +
            "ORDER BY r.createdAt DESC")
    List<Review> findActiveAssignedReviewsByUserId(@Param("userId") Long userId);

    @Query("SELECT r FROM Review r " +
            "LEFT JOIN FETCH r.submission s " +
            "LEFT JOIN FETCH s.assignment " +
            "LEFT JOIN FETCH s.author " +
            "WHERE r.reviewer.id = :userId " +
            "AND r.isCompleted = false " +
            "ORDER BY " +
            "  CASE WHEN r.isActive = true THEN 0 ELSE 1 END, " +
            "  r.createdAt ASC")
    List<Review> findPendingReviewsByUserId(@Param("userId") Long userId);

    @Query("SELECT r FROM Review r " +
            "LEFT JOIN FETCH r.submission s " +
            "LEFT JOIN FETCH s.author " +
            "WHERE r.reviewer.id = :userId AND r.isActive = false AND r.isCompleted = true " +
            "ORDER BY r.createdAt DESC")
    List<Review> findCompletedReviewsByUserId(@Param("userId") Long userId);

    @Query("SELECT COUNT(r) > 0 FROM Review r WHERE r.reviewer.id = :userId AND r.isActive = true AND r.isCompleted = false")
    boolean existsActiveReviewByUserId(@Param("userId") Long userId);

    @Query("SELECT r.reviewer.id, COUNT(r) " +
            "FROM Review r " +
            "WHERE r.reviewer.id IN :userIds " +
            "GROUP BY r.reviewer.id")
    List<Object[]> countAllAssignedReviewsByUserIds(@Param("userIds") List<Long> userIds);

    @Query("SELECT DISTINCT r FROM Review r " +
            "LEFT JOIN FETCH r.submission s " +
            "LEFT JOIN FETCH s.assignment " +
            "LEFT JOIN FETCH s.author " +
            "LEFT JOIN FETCH r.reviewer " +
            "WHERE r.reviewer.id = :userId " +
            "ORDER BY " +
            "  r.isCompleted ASC, " +
            "  r.isActive DESC, " +
            "  r.createdAt DESC")
    List<Review> findAllReviewsWithAllStatuses(@Param("userId") Long userId);

    @EntityGraph(attributePaths = { "reviewer", "submission.assignment", "submission.author" })
    @Query("SELECT r FROM Review r WHERE r.submission.id = :submissionId")
    List<Review> findBySubmissionId(@Param("submissionId") Long submissionId);

        @Query("SELECT r FROM Review r " +
                "LEFT JOIN FETCH r.submission s " +
                "LEFT JOIN FETCH s.assignment a " +
                "LEFT JOIN FETCH a.course c " +
                "LEFT JOIN FETCH s.author " +
                "LEFT JOIN FETCH r.reviewer " +
                "WHERE r.id = :reviewId")
        Optional<Review> findByIdWithDetails(@Param("reviewId") Long reviewId);

        @Query("SELECT r FROM Review r WHERE r.submission.id = :submissionId AND r.isCompleted = true")
        List<Review> findCompletedReviewsBySubmissionId(@Param("submissionId") Long submissionId);

        @Query("SELECT COUNT(r) FROM Review r WHERE r.submission.id = :submissionId AND r.isCompleted = true")
        Long countCompletedReviewsBySubmissionId(@Param("submissionId") Long submissionId);
}