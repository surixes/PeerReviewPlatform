package com.example.peer_review_platform.models.entities;

import java.util.ArrayList;
import java.util.List;

import com.example.peer_review_platform.models.enums.CourseRoles;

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
@Table(name = "courses")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Course extends BaseEntity {

    @Column(nullable = false, length = 100)
    private String title;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id")
    private User owner;

    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Assignment> assignments = new ArrayList<>();

    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CourseMembership> memberships = new ArrayList<>();
    
        public void addAssignment(Assignment assignment) {
        assignments.add(assignment);
        assignment.setCourse(this);
    }

    public void removeAssignment(Assignment assignment) {
        assignments.remove(assignment);
        assignment.setCourse(null);
    }

    public void addMembership(CourseMembership membership) {
        memberships.add(membership);
        membership.setCourse(this);
    }

    public void removeMembership(CourseMembership membership) {
        memberships.remove(membership);
        membership.setCourse(null);
    }

    public List<User> getTeachers() {
        return memberships.stream()
                .filter(membership -> CourseRoles.TEACHER.equals(membership.getRole()))
                .map(CourseMembership::getUser)
                .toList();
    }

    public List<User> getStudents() {
        return memberships.stream()
                .filter(membership -> CourseRoles.STUDENT.equals(membership.getRole()))
                .map(CourseMembership::getUser)
                .toList();
    }

    @Override
    public String toString() {
        return "Course{" +
                "id=" + getId() +
                ", title='" + title + '\'' +
                ", owner=" + (owner != null ? owner.getUsername() : "null") +
                '}';
    }
    
}
