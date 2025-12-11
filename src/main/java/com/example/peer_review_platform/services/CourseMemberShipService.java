package com.example.peer_review_platform.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.peer_review_platform.dtos.CourseStudentDto;

@Service
public interface CourseMemberShipService {
    List<CourseStudentDto> getStudentsByCourseId(Long courseId, Long userId);

    void addMemberInCourse(Long userId, Long courseId, Long studentId);

    void deleteMemberFromCourse(Long userId, Long courseId, Long studentId);
}
