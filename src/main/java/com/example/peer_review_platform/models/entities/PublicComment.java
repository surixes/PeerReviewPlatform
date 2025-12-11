package com.example.peer_review_platform.models.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "public_comments")
public class PublicComment extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "submission_id", nullable = false)
    private Submission submission;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;

    private Boolean isAnonymous = false;

    private Integer upvotes = 0;

    private Integer downvotes = 0;

    public PublicComment(Submission submission, User author, String content) {
        this.submission = submission;
        this.author = author;
        this.content = content;
        this.isAnonymous = false;
        this.upvotes = 0;
        this.downvotes = 0;
    }

}