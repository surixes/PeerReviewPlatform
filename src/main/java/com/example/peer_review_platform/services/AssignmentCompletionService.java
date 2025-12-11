package com.example.peer_review_platform.services;

import com.example.peer_review_platform.dtos.ReviewSubmissionDto;

public interface AssignmentCompletionService {
    void processReviewCompletion(Long reviewId, ReviewSubmissionDto submissionDto, String reviewerUsername);

    boolean isAssignmentLocked(Long submissionId);
}
