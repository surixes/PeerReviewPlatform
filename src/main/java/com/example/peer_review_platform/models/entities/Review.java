package com.example.peer_review_platform.models.entities;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Transient;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Setter
@Getter
@Table(name = "reviews")
@NoArgsConstructor
@AllArgsConstructor
public class Review extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "submission_id", nullable = false)
    private Submission submission;
   
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewer_id", nullable = false)
    private User reviewer;

    @Column(name = "score")
    private Integer score = 0;

    @Column(columnDefinition = "TEXT")
    private String comment;

    @Column(name = "is_anonymous")
    private Boolean isAnonymous = false;

    @Column(name = "is_completed")
    private Boolean isCompleted = false;

    @Column(name = "is_active")
    private Boolean isActive = false;

    @OneToMany(mappedBy = "review", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ReviewFeedback> feedbacks = new ArrayList<>();

    public Submission getSubmission() {
        return submission;
    }

    public void setSubmission(Submission submission) {
        this.submission = submission;
    }

    public User getReviewer() {
        return reviewer;
    }

    public void setReviewer(User reviewer) {
        this.reviewer = reviewer;
    }

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public boolean isAnonymous() {
        return isAnonymous;
    }

    public void setAnonymous(boolean isAnonymous) {
        this.isAnonymous = isAnonymous;
    }

    public boolean isCompleted() {
        return isCompleted;
    }

    public void setCompleted(boolean isCompleted) {
        this.isCompleted = isCompleted;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        this.isActive = isActive;
    }

    public List<ReviewFeedback> getFeedbacks() {
        return feedbacks;
    }

    public void setFeedbacks(List<ReviewFeedback> feedbacks) {
        this.feedbacks = feedbacks;
    }

    public void addFeedback(ReviewFeedback feedback) {
        feedbacks.add(feedback);
        feedback.setReview(this);
    }

    public void removeFeedback(ReviewFeedback feedback) {
        feedbacks.remove(feedback);
        feedback.setReview(null);
    }

    @Transient
    public String getStatus() {
        if (Boolean.TRUE.equals(isCompleted) && Boolean.FALSE.equals(isActive)) {
            return "Завершено";
        } else if (Boolean.TRUE.equals(isActive) && Boolean.FALSE.equals(isCompleted)) {
            return "В процессе";
        } else if (Boolean.FALSE.equals(isActive) && Boolean.FALSE.equals(isCompleted)) {
            return "Ожидает проверки";
        } else {
            return "Неизвестная ошибка";
        }
    }
    
}
