package com.example.peer_review_platform.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.peer_review_platform.models.entities.Assignment;
import com.example.peer_review_platform.models.entities.Submission;
import com.example.peer_review_platform.models.entities.User;

@Repository
public interface SubmissionRepository extends JpaRepository<Submission, Integer> {
    
    Submission findById(Long submissionId);

    List<Submission> findByAssignment(Assignment assignment);

    List<Submission> findByAssignmentId(Integer assignmentId);

    List<Submission> findByAssignmentOrderByCreatedAtDesc(Assignment assignment);

    List<Submission> findByAuthor(User author);

    List<Submission> findByAuthorId(Long authorId);

    List<Submission> findByAuthorOrderByCreatedAtDesc(User author);

    List<Submission> findTop20ByOrderByCreatedAtDesc();

    Boolean existsByAuthorIdAndAssignmentId(Long userId, Long assignmentId);

    @Query("SELECT s FROM Submission s JOIN Review r ON s.id = r.submission.id WHERE r.id = :reviewId")
    Optional<Submission> findByReviewId(@Param("reviewId") Long reviewId);    
}