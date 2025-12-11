package com.example.peer_review_platform.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.example.peer_review_platform.models.entities.Course;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {

    @EntityGraph(attributePaths = { "owner" })
    @Query("SELECT c FROM Course c ORDER BY c.id ASC")
    List<Course> findAllOrderByIdAsc();

    boolean existsByTitle(String title);
}
