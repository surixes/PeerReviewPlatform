package com.example.peer_review_platform.services;

import java.util.List;

import com.example.peer_review_platform.dtos.AssignedReviewsMainPage;
import com.example.peer_review_platform.dtos.CompletedReviewsProfileDto;
import com.example.peer_review_platform.dtos.MyReviewsMainPageDto;
import com.example.peer_review_platform.dtos.PendingReviewsMainPageDto;
import com.example.peer_review_platform.dtos.ReviewDataForReviewPageDto;
import com.example.peer_review_platform.dtos.ReviewProfileDto;
import com.example.peer_review_platform.dtos.ReviewSubmissionDto;

public interface ReviewService {

    PendingReviewsMainPageDto getActiveReviewForUser(Long userId);

    List<PendingReviewsMainPageDto> getAssignedToReviewSubmissionsForUser(Long userId);

    List<AssignedReviewsMainPage> getPendingReviewsForAssignedSubmissionForUser(Long userId);

    List<MyReviewsMainPageDto> getCompletedReviewsForUser(Long userId);

    void createReview(Long submissionId, Long reviewerId);

    List<ReviewProfileDto> getAssignedReviewsForUser(Long userId);

    List<CompletedReviewsProfileDto> getCompletedReviewsForProfile(Long userId);

    ReviewDataForReviewPageDto getReviewDataForReview(Long reviewId);

    void submitReview(Long reviewId, ReviewSubmissionDto submissionDto, String reviewerUsername);

    boolean canSubmitReview(Long reviewId, String username);

}