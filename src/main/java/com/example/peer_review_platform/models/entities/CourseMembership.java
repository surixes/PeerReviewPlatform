package com.example.peer_review_platform.models.entities;

import com.example.peer_review_platform.models.enums.CourseRoles;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "course_memberships")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CourseMembership extends BaseEntity {
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id")
    private Course course;

    @Enumerated
    @Column(nullable = false, length = 20)
    private CourseRoles role = CourseRoles.STUDENT;

}
