package com.example.peer_review_platform.models.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "review_feedback")
@NoArgsConstructor
@AllArgsConstructor
public class ReviewFeedback extends BaseEntity {
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "review_id")
    private Review review;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id")
    private User author;

    @Column(name = "helpful")
    private Boolean helpful;

    @Column(columnDefinition = "TEXT")
    private String comment;

    public Review getReview() {
        return review;
    }

    public void setReview(Review review) {
        this.review = review;
    }

    public User getAuthor() {
        return author;
    }

    public void setAuthor(User author) {
        this.author = author;
    }

    public boolean isHelpful() {
        return helpful;
    }

    public void setHelpful(boolean helpful) {
        this.helpful = helpful;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public boolean isPositiveFeedback() {
        return Boolean.TRUE.equals(helpful);
    }

    public boolean isNegativeFeedback() {
        return Boolean.FALSE.equals(helpful);
    }

    public boolean hasFeedback() {
        return helpful != null || (comment != null && !comment.trim().isEmpty());
    }
    
}
