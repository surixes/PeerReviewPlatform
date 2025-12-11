package com.example.peer_review_platform.dtos;

import java.util.List;

import com.example.peer_review_platform.models.entities.Course;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CoursesCreatePageDto {
    private List<Course> courses;
}
