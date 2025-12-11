package com.example.peer_review_platform.dtos;

import java.time.LocalDateTime;

import com.example.peer_review_platform.models.entities.Course;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AssignmentCreatePageDto {
    private Long id;
    private String title;
    private Course course;
    private String description;
    private LocalDateTime createdAt;
    private Integer reviewsRequired;
    private Integer coinsCost;
}
