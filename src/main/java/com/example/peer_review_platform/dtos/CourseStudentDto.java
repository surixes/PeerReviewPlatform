package com.example.peer_review_platform.dtos;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CourseStudentDto {
    private Long id;
    private String username;
    private String email;
    private String fullName;
    private LocalDateTime joinedAt;
    private Integer coins;
}