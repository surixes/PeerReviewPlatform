package com.example.peer_review_platform.services;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.peer_review_platform.dtos.CoursesCreatePageDto;
import com.example.peer_review_platform.models.entities.Course;
import com.example.peer_review_platform.models.entities.User;
import com.example.peer_review_platform.models.enums.UserRoles;
import com.example.peer_review_platform.models.exceptions.CourseNotFoundException;
import com.example.peer_review_platform.repositories.CourseRepository;
import com.example.peer_review_platform.repositories.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public CoursesCreatePageDto getAllCourses() {
        List<Course> courses = courseRepository.findAllOrderByIdAsc();
        CoursesCreatePageDto dtoList = new CoursesCreatePageDto();
        dtoList.setCourses(courses);
        return dtoList;
    }

    @Override
    @Transactional
    public void createCourse(Long userId, String title) {
        User user = userRepository.findUserById(userId);
        boolean hasPermission = user.getRoles().stream()
                .anyMatch(role -> UserRoles.TEACHER.equals(role.getName()) ||
                        UserRoles.ADMIN.equals(role.getName()));
        if (!hasPermission) {
            throw new SecurityException("Только преподаватели и администраторы могут создавать курсы. " +
                    "Ваша роль: " + user.getRoles().stream()
                            .map(role -> role.getName().name())
                            .collect(Collectors.joining(", ")));
        }

        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Название курса не может быть пустым");
        }

        String trimmedTitle = title.trim();

        boolean courseExists = courseRepository.existsByTitle(trimmedTitle);
        if (courseExists) {
            throw new IllegalArgumentException("Курс с названием '" + trimmedTitle + "' уже существует");
        }
        Course course = new Course();
        course.setOwner(user);
        course.setTitle(trimmedTitle);
        courseRepository.save(course);
    }

    @Override
    @Transactional
    public void updateCourse(Long userId, Long courseId, String title) {
        User user = userRepository.findUserById(userId);
        Course course = courseRepository.findById(courseId).orElseThrow(() -> new CourseNotFoundException("Нет курса с ID:" + courseId));
        boolean hasPermission = user.getRoles().stream()
                .anyMatch(role -> UserRoles.TEACHER.equals(role.getName()) ||
                        UserRoles.ADMIN.equals(role.getName()));
        if (!hasPermission) {
            throw new SecurityException("Только преподаватели и администраторы могут создавать курсы. " +
                    "Ваша роль: " + user.getRoles().stream()
                            .map(role -> role.getName().name())
                            .collect(Collectors.joining(", ")));
        }

        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Название курса не может быть пустым");
        }

        if (title.trim().equals(course.getTitle())) {
            throw new IllegalArgumentException("Название курса не может быть таким же");
        }


        course.setTitle(title.trim());
        course.setUpdatedAt(LocalDateTime.now());
        courseRepository.save(course);
    }

    @Override
    @Transactional
    public void deleteCourse(Long userId, Long courseId) {
        User user = userRepository.findUserById(userId);
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new CourseNotFoundException("Нет курса с ID:" + courseId));
        boolean hasPermission = user.getRoles().stream()
                .anyMatch(role -> UserRoles.TEACHER.equals(role.getName()) ||
                        UserRoles.ADMIN.equals(role.getName()));
        if (!hasPermission) {
            throw new SecurityException("Только преподаватели и администраторы могут создавать курсы. " +
                    "Ваша роль: " + user.getRoles().stream()
                            .map(role -> role.getName().name())
                            .collect(Collectors.joining(", ")));
        }

        courseRepository.delete(course);
    }

}
