package com.example.peer_review_platform.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.peer_review_platform.models.entities.Course;
import com.example.peer_review_platform.models.entities.CourseMembership;
import com.example.peer_review_platform.models.entities.User;

@Repository
public interface CourseMembershipRepository extends JpaRepository<CourseMembership, Long> {

    @Query("SELECT cm.user FROM CourseMembership cm " +
            "WHERE cm.course.id = :courseId " +
            "ORDER BY cm.user.fullName ASC")
    List<User> findUsersByCourseId(@Param("courseId") Long courseId);

    @Query("SELECT COUNT(cm) > 0 FROM CourseMembership cm WHERE cm.course.id = :courseId AND cm.user.id = :studentId")
    boolean existsByCourseIdAndStudentId(@Param("courseId") Long courseId, @Param("studentId") Long studentId);

    CourseMembership findByCourseAndUser(Course course, User user);
}