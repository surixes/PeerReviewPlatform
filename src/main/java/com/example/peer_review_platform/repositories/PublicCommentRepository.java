package com.example.peer_review_platform.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.peer_review_platform.models.entities.PublicComment;

public interface PublicCommentRepository extends JpaRepository<PublicComment, Long> {
    List<PublicComment> findBySubmissionIdOrderByCreatedAtDesc(Integer submissionId);

    List<PublicComment> findByAuthorId(Integer authorId);

    Integer countBySubmissionId(Integer submissionId);

    @Query("""
                SELECT c FROM PublicComment c
                JOIN FETCH c.author
                WHERE c.submission.id = :submissionId
                ORDER BY c.createdAt DESC
            """)
    List<PublicComment> findAllBySubmissionIdOrderByCreatedAtDesc(@Param("submissionId") Long submissionId);

    @Query("SELECT pc FROM PublicComment pc WHERE pc.submission.id = :submissionId ORDER BY (pc.upvotes - pc.downvotes) DESC")
    List<PublicComment> findTopCommentsBySubmissionId(@Param("submissionId") Integer submissionId);
}