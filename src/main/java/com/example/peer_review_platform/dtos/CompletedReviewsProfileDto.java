package com.example.peer_review_platform.dtos;

import java.time.LocalDateTime;
import java.util.List;

import com.example.peer_review_platform.models.entities.Assignment;
import com.example.peer_review_platform.models.entities.Review;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CompletedReviewsProfileDto {
    private Assignment assignment;
    private LocalDateTime createdAt;
    private String fileUrl;
    private String reviewsDone;
    private List<Review> reviews;
    private String reviewsRequired;
    private Double averageScore;
}
