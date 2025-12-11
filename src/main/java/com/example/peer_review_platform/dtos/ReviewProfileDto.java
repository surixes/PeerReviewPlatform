package com.example.peer_review_platform.dtos;

import com.example.peer_review_platform.models.entities.Submission;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReviewProfileDto {
    private Long id;
    private Submission submission;
    private Boolean completed;
    private Boolean active;
    private String score;
}
