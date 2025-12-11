package com.example.peer_review_platform.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AssignmentProfileDto {
    private String id;
    private String title;
    private String description;
    private String reviewsRequired;
    private String coinsCost;
    //private String courseTitle;
}