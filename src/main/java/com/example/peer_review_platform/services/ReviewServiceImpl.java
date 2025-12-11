package com.example.peer_review_platform.services;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.peer_review_platform.dtos.AssignedReviewsMainPage;
import com.example.peer_review_platform.dtos.CompletedReviewsProfileDto;
import com.example.peer_review_platform.dtos.MyReviewsMainPageDto;
import com.example.peer_review_platform.dtos.PendingReviewsMainPageDto;
import com.example.peer_review_platform.dtos.ReviewDataForReviewPageDto;
import com.example.peer_review_platform.dtos.ReviewProfileDto;
import com.example.peer_review_platform.dtos.ReviewSubmissionDto;
import com.example.peer_review_platform.models.entities.Review;
import com.example.peer_review_platform.models.entities.Submission;
import com.example.peer_review_platform.models.entities.User;
import com.example.peer_review_platform.repositories.ReviewRepository;
import com.example.peer_review_platform.repositories.SubmissionRepository;
import com.example.peer_review_platform.repositories.UserRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import com.example.peer_review_platform.models.exceptions.ReviewNotFoundException;
import com.example.peer_review_platform.models.exceptions.UserNotFoundException;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    @Value("${app.upload.directory}")
    private String uploadDir;
    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final SubmissionRepository submissionRepository;
    private final AssignmentCompletionService assignmentCompletionService;

    @Override
    @Transactional(readOnly = true)
    public PendingReviewsMainPageDto getActiveReviewForUser(Long userId) { // Not used
        Review review = reviewRepository.findActiveReviewByUserId(userId);
        if (review == null) {
            throw new ReviewNotFoundException("Ревью для этого пользователя '" + userId + "' не найдено");
        }
        PendingReviewsMainPageDto dto = new PendingReviewsMainPageDto();
        dto.setCode("PR-" + (review.getId() != null ? review.getId() : "unknown"));
        dto.setReviewer("User_"
                + (review.getSubmission().getAuthor().getId() != null ? review.getSubmission().getAuthor().getId()
                        : "unknown"));
        dto.setStatus(determineStatus(review.getIsActive(), review.getIsCompleted()));
        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PendingReviewsMainPageDto> getAssignedToReviewSubmissionsForUser(Long userId) {
        List<Review> reviews = reviewRepository.findActiveAssignedReviewsByUserId(userId);
        List<PendingReviewsMainPageDto> pendingReview = new ArrayList<>();
        for (Review review : reviews) {
            PendingReviewsMainPageDto dto = new PendingReviewsMainPageDto();
            dto.setCode(review.getSubmission().getAssignment()
                    .getTitle() != null ? review.getSubmission().getAssignment().getTitle() : "unknown");
            dto.setReviewer("User_"
                    + (review.getReviewer().getId() != null ? review.getReviewer().getId()
                            : "unknown"));
            dto.setStatus(determineStatus(review.getIsActive(), review.getIsCompleted()));
            pendingReview.add(dto);
        }
        return pendingReview;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssignedReviewsMainPage> getPendingReviewsForAssignedSubmissionForUser(Long userId) {
        List<Review> reviews = reviewRepository.findPendingReviewsByUserId(userId);
        List<AssignedReviewsMainPage> pendingReview = new ArrayList<>();
        for (Review review : reviews) {
            AssignedReviewsMainPage dto = new AssignedReviewsMainPage();
            dto.setCode(review.getSubmission().getAssignment().getTitle() != null
                    ? review.getSubmission().getAssignment().getTitle()
                    : "unknown");
            dto.setAuthor("User_"
                    + (review.getSubmission().getAuthor().getId() != null ? review.getSubmission().getAuthor().getId()
                            : "unknown"));
            dto.setStatus(determineStatus(review.getIsActive(), review.getIsCompleted()));
            pendingReview.add(dto);
        }
        return pendingReview;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MyReviewsMainPageDto> getCompletedReviewsForUser(Long userId) {
        List<Review> reviews = reviewRepository.findCompletedReviewsByUserId(userId);
        List<MyReviewsMainPageDto> pendingReview = new ArrayList<>();
        for (Review review : reviews) {
            MyReviewsMainPageDto dto = new MyReviewsMainPageDto();
            dto.setCode(review.getSubmission().getAssignment().getTitle() != null ? review.getSubmission()
                    .getAssignment().getTitle() : "unknown");
            dto.setAuthor("User_"
                    + (review.getSubmission().getAuthor().getId() != null ? review.getSubmission().getAuthor().getId()
                            : "unknown"));
            pendingReview.add(dto);
        }
        return pendingReview;
    }

    @Override
    @Transactional
    public void createReview(Long submissionId, Long reviewerId) {
        Submission submission = submissionRepository.findById(submissionId);

        User reviewer = userRepository.findById(reviewerId).orElseThrow(() -> new UserNotFoundException(
                String.format("Пользователь с ID %d не найден", reviewerId)));

        Review review = new Review();
        review.setSubmission(submission);
        review.setReviewer(reviewer);

        Review savedReview = reviewRepository.save(review);

        log.info("Создана проверка: submission={}, reviewer={}, reviewId={}",
                submissionId, reviewerId, savedReview.getId());

    }

    @Override
    @Transactional(readOnly = true)
    public List<ReviewProfileDto> getAssignedReviewsForUser(Long userId) {
        List<Review> reviews = reviewRepository.findPendingReviewsByUserId(userId);
        List<ReviewProfileDto> pendingReview = new ArrayList<>();
        for (Review review : reviews) {
            ReviewProfileDto dto = new ReviewProfileDto();
            dto.setId(review.getId());
            dto.setSubmission(review.getSubmission());
            dto.setScore(review.getScore().toString());
            dto.setCompleted(review.getIsCompleted());
            dto.setActive(review.getIsActive());
            pendingReview.add(dto);
        }
        return pendingReview;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CompletedReviewsProfileDto> getCompletedReviewsForProfile(Long userId) {
        List<Submission> submissions = submissionRepository.findByAuthorId(userId);

        if (submissions.isEmpty()) {
            return new ArrayList<>();
        }

        List<CompletedReviewsProfileDto> result = new ArrayList<>();

        for (Submission submission : submissions) {
            CompletedReviewsProfileDto dto = new CompletedReviewsProfileDto();
            dto.setAssignment(submission.getAssignment());
            dto.setFileUrl(submission.getFileUrl());
            dto.setCreatedAt(submission.getCreatedAt());
            dto.setReviewsDone(submission.getReviewsDone().toString());
            dto.setReviewsRequired(submission.getAssignment().getReviewsRequired().toString());

            List<Review> reviews = reviewRepository.findBySubmissionId(submission.getId());
            dto.setReviews(reviews);

            if (reviews != null && !reviews.isEmpty()) {
                double totalScore = 0;
                int scoredReviews = 0;

                for (Review review : reviews) {
                    if (review.getScore() != null) {
                        totalScore += review.getScore();
                        scoredReviews++;
                    }
                }

                if (scoredReviews > 0) {
                    dto.setAverageScore(Math.round((totalScore / scoredReviews) * 100.0) / 100.0);
                }
            }

            result.add(dto);
        }

        result.sort((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()));

        return result;
    }

    @Override
    @Transactional
    public ReviewDataForReviewPageDto getReviewDataForReview(Long reviewId) {
        Review review = reviewRepository.findByIdWithDetails(reviewId)
                .orElseThrow(() -> new EntityNotFoundException("Review not found with id: " + reviewId));
        ReviewDataForReviewPageDto reviewDataForReviewPageDto = new ReviewDataForReviewPageDto();
        reviewDataForReviewPageDto.setReview(review);
        reviewDataForReviewPageDto.setId(reviewId.toString());
        review.setIsActive(true);

        Submission sub = submissionRepository.findByReviewId(reviewId)
                .orElseThrow(() -> new EntityNotFoundException("Code not found for review id: " + reviewId));
            String fileUrl = sub.getFileUrl();
            String codeText = "[файл недоступен]";
            if (fileUrl != null) {
                try {
                    Resource resource = loadFile(fileUrl);

                    try (InputStream inputStream = resource.getInputStream()) {
                        codeText = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
                    }
                } catch (IOException ex) {
                    log.warn("Не удалось прочитать файл для submission id={} url={}: {}", sub.getId(), fileUrl,
                            ex.toString());
                    codeText = "[ошибка чтения файла]";
                }
            }
            reviewDataForReviewPageDto.setCode(codeText);

        return reviewDataForReviewPageDto;
    }

    @Override
    @Transactional
    public void submitReview(Long reviewId, ReviewSubmissionDto submissionDto, String reviewerUsername) {
        assignmentCompletionService.processReviewCompletion(reviewId, submissionDto, reviewerUsername);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean canSubmitReview(Long reviewId, String username) {
        Review review = reviewRepository.findById(reviewId).orElse(null);
        if (review == null)
            return false;

        if (!review.getReviewer().getUsername().equals(username)) {
            return false;
        }

        if (review.getIsCompleted()) {
            return false;
        }

        return !assignmentCompletionService.isAssignmentLocked(review.getSubmission().getId());
    }

    private String determineStatus(Boolean isActive, Boolean isComplited) {
        if (Boolean.TRUE.equals(isComplited) && Boolean.FALSE.equals(isActive)) {
            return "Завершено";
        } else if (Boolean.TRUE.equals(isActive) && Boolean.FALSE.equals(isComplited)) {
            return "В процессе";
        } else if (Boolean.FALSE.equals(isActive) && Boolean.FALSE.equals(isComplited)) {
            return "Ожидает";
        } else {
            return "Неизвестная ошибка";
        }
    }

    private Resource loadFile(String filename) throws IOException {
        if (filename == null || filename.isBlank()) {
            throw new NoSuchFileException("Filename is empty");
        }

        Path fsPath = Paths.get(uploadDir).resolve(filename).normalize();
        log.debug("Trying filesystem path: {}", fsPath.toAbsolutePath().toString());
        if (Files.exists(fsPath) && Files.isRegularFile(fsPath)) {
            Resource resource = new UrlResource(fsPath.toUri());
            if (resource.exists() && resource.isReadable()) {
                return resource;
            }
        }

        String classpathCandidate = Paths.get("uploads", "submissions", filename).toString().replace('\\', '/');
        log.debug("Trying classpath resource: {}", classpathCandidate);
        ClassPathResource cpResource = new ClassPathResource(classpathCandidate);
        if (cpResource.exists()) {
            return cpResource;
        }

        String altClasspath = filename.replace('\\', '/');
        log.debug("Trying alternative classpath resource: {}", altClasspath);
        ClassPathResource cpAlt = new ClassPathResource(altClasspath);
        if (cpAlt.exists()) {
            return cpAlt;
        }

        String msg = String.format("File not found in filesystem (%s) or classpath (uploads/submissions/%s)",
                fsPath.toString(), filename);
        throw new IOException(msg);
    }

}
