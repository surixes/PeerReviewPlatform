package com.example.peer_review_platform.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SubmissionCreateDto {
    private Long assignmentId;
    private Long authorId;
    private Long reviewerId;
    private String fileUrl;
}