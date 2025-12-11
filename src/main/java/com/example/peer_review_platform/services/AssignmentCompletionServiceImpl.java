package com.example.peer_review_platform.services;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.peer_review_platform.dtos.ReviewSubmissionDto;
import com.example.peer_review_platform.models.entities.CoinTransaction;
import com.example.peer_review_platform.models.entities.Review;
import com.example.peer_review_platform.models.entities.Submission;
import com.example.peer_review_platform.models.entities.User;
import com.example.peer_review_platform.models.exceptions.AccessDeniedException;
import com.example.peer_review_platform.repositories.CoinTransactionRepository;
import com.example.peer_review_platform.repositories.ReviewRepository;
import com.example.peer_review_platform.repositories.SubmissionRepository;
import com.example.peer_review_platform.repositories.UserRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class AssignmentCompletionServiceImpl implements AssignmentCompletionService {

    private final ReviewRepository reviewRepository;
    private final SubmissionRepository submissionRepository;
    private final UserRepository userRepository;
    private final CoinTransactionRepository coinTransactionRepository;

    @Transactional
    public void processReviewCompletion(Long reviewId, ReviewSubmissionDto submissionDto, String reviewerUsername) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new EntityNotFoundException("Review not found: " + reviewId));

        validateReview(review, reviewerUsername);

        updateReview(review, submissionDto);

        Submission submission = updateSubmissionStats(review.getSubmission());

        awardReviewer(review);

        checkAndUpdateAssignmentStatus(submission);

        log.info("Обработка проверки {} завершена. Оценка: {}, Submission: {}, Reviews done: {}/{}",
                reviewId, submissionDto.getScore(), submission.getId(),
                submission.getReviewsDone(), submission.getAssignment().getReviewsRequired());
    }

    private void validateReview(Review review, String reviewerUsername) {
        if (!review.getReviewer().getUsername().equals(reviewerUsername)) {
            throw new AccessDeniedException("You are not the reviewer for this review");
        }

        if (review.getIsCompleted()) {
            throw new IllegalStateException("Эта проверка уже завершена");
        }
    }

    private void updateReview(Review review, ReviewSubmissionDto submissionDto) {
        if (submissionDto.getScore() < 0 || submissionDto.getScore() > 10) {
            throw new IllegalArgumentException("Score must be between 0 and 10");
        }

        review.setScore(submissionDto.getScore());
        review.setComment(submissionDto.getComment());
        review.setIsCompleted(true);
        review.setIsActive(false);
        review.setUpdatedAt(LocalDateTime.now());

        reviewRepository.save(review);
    }

    private Submission updateSubmissionStats(Submission submission) {
        List<Review> completedReviews = reviewRepository
                .findCompletedReviewsBySubmissionId(submission.getId());
        int reviewsDone = (int) completedReviews.stream()
                .filter(Review::getIsCompleted)
                .count();
        submission.setReviewsDone(reviewsDone);

        if (!completedReviews.isEmpty()) {
            double averageScore = completedReviews.stream()
                    .mapToInt(Review::getScore)
                    .average()
                    .orElse(0.0);
            submission.setAverageScore(averageScore);
        } else {
            submission.setAverageScore(0.0);
        }

        submission.setUpdatedAt(LocalDateTime.now());
        return submissionRepository.save(submission);
    }

    private void awardReviewer(Review review) {
        User reviewer = review.getReviewer();
        Submission submission = review.getSubmission();

        int coinsToAdd = 1;

        reviewer.setCoins(reviewer.getCoins() + coinsToAdd);
        userRepository.save(reviewer);

        CoinTransaction transaction = new CoinTransaction();
        transaction.setUser(reviewer);
        transaction.setAmount(coinsToAdd);
        transaction.setReason("Начисление за проверку работы: " +
                submission.getAssignment().getTitle());
        transaction.setCreatedAt(LocalDateTime.now());
        coinTransactionRepository.save(transaction);

        log.info("Начислено {} монет пользователю {} за проверку работы {}",
                coinsToAdd, reviewer.getUsername(), submission.getId());
    }

    private void checkAndUpdateAssignmentStatus(Submission submission) {
        int reviewsRequired = submission.getAssignment().getReviewsRequired();
        int reviewsDone = submission.getReviewsDone();

        if (reviewsDone >= reviewsRequired) {
            submission.setIsCompleted(true);
            submissionRepository.save(submission);

            log.info("Задание {} завершено! Выполнено проверок: {}/{}",
                    submission.getId(), reviewsDone, reviewsRequired);

        }
    }

    @Transactional(readOnly = true)
    public boolean isAssignmentLocked(Long submissionId) {
        Submission submission = submissionRepository.findById(submissionId);

        return submission.getIsCompleted() &&
                submission.getReviewsDone() >= submission.getAssignment().getReviewsRequired();
    }

}