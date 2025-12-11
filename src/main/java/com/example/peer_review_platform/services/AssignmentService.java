package com.example.peer_review_platform.services;

import java.util.List;

import com.example.peer_review_platform.dtos.AssignmentCreatePageDto;
import com.example.peer_review_platform.dtos.AssignmentProfileDto;

public interface AssignmentService {
    List<AssignmentProfileDto> getUsersAssignments(Long userid);

    List<AssignmentCreatePageDto> getAllAssignments();

    void createAssignment(Long userId, Long courseId, String title, String description, Integer reviewsRequired,
            Integer coinsCost);

    void updateAssignment(Long userId, Long assignmentId, Long courseId, String title, String description, Integer reviewsRequired,
            Integer coinsCost);

    void deleteAssignment(Long userId, Long assignmentId);
}
