package com.example.peer_review_platform.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.peer_review_platform.models.entities.Assignment;

@Repository
public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
    @Query("SELECT a FROM Assignment a " +
            "WHERE a.course.id IN :courseIds " +
            "AND a.id NOT IN (" +
            "  SELECT s.assignment.id FROM Submission s " +
            "  WHERE s.author.id = :userId" +
            ") " +
            "ORDER BY a.createdAt DESC")
    List<Assignment> findAssignmentsByCourseIdsNotSubmitted(@Param("courseIds") List<Long> courseIds, @Param("userId") Long userId);

    @Query("SELECT DISTINCT a FROM Assignment a " +
                    "JOIN a.course c " +
                    "WHERE EXISTS (" +
                    "    SELECT 1 FROM CourseMembership cm " +
                    "    WHERE cm.course = c AND cm.user.id = :userId" +
                    ") " +
                    "AND NOT EXISTS (" +
                    "    SELECT 1 FROM Submission s " +
                    "    WHERE s.assignment = a AND s.author.id = :userId " +
                    "    AND s.isCompleted = true" +
                    ") " +
                    "ORDER BY a.createdAt DESC")
    List<Assignment> findAvailableAssignmentsForUser(@Param("userId") Long userId);

    @Query("SELECT a FROM Assignment a " +
            "WHERE a.course.id = :courseId " +
            "AND a.id NOT IN (" +
            "  SELECT s.assignment.id FROM Submission s " +
            "  WHERE s.author.id = :userId" +
            ") " +
            "ORDER BY a.createdAt DESC")
    List<Assignment> findByCourseIdAndNotSubmittedByUser(@Param("courseId") Long courseId, @Param("userId") Long userId);
    
    List<Assignment> findByCourseId(Long courseId);

    Optional<Assignment> findById(Long assignmentId);
    
    @EntityGraph(attributePaths = {"course", "course.owner"})
    List<Assignment> findAllByOrderByIdAsc();

    boolean existsByTitle(String title);

    boolean existsByCourseIdAndTitle(Long courseId, String title);
}
