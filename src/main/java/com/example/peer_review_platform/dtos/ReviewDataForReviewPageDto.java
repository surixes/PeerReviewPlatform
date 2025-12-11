package com.example.peer_review_platform.dtos;

import com.example.peer_review_platform.models.entities.Review;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReviewDataForReviewPageDto {
    private String id;
    private Review review;
    private String code;
}
