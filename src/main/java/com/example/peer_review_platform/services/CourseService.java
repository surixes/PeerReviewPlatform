package com.example.peer_review_platform.services;

import org.springframework.stereotype.Service;

import com.example.peer_review_platform.dtos.CoursesCreatePageDto;

@Service
public interface CourseService {

    CoursesCreatePageDto getAllCourses();
    
    void createCourse(Long userId, String title);

    void updateCourse(Long userId, Long courseId, String title);

    void deleteCourse(Long userId, Long courseId);
}
