package com.example.peer_review_platform.services;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.peer_review_platform.dtos.AssignmentCreatePageDto;
import com.example.peer_review_platform.dtos.AssignmentProfileDto;
import com.example.peer_review_platform.models.entities.Assignment;
import com.example.peer_review_platform.models.entities.Course;
import com.example.peer_review_platform.models.entities.User;
import com.example.peer_review_platform.models.enums.UserRoles;
import com.example.peer_review_platform.models.exceptions.AssignmentNotFoundException;
import com.example.peer_review_platform.models.exceptions.CourseNotFoundException;
import com.example.peer_review_platform.repositories.AssignmentRepository;
import com.example.peer_review_platform.repositories.CourseRepository;
import com.example.peer_review_platform.repositories.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class AssignmentServiceImpl implements AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;

    @Override
    @Transactional(readOnly = true)
    public List<AssignmentProfileDto> getUsersAssignments(Long userId) {
        List<Assignment> assignments = assignmentRepository.findAvailableAssignmentsForUser(userId);
        List<AssignmentProfileDto> assignmentProfileDtos = new ArrayList<>();

        for (Assignment assignment : assignments) {
            AssignmentProfileDto dto = new AssignmentProfileDto();
            dto.setCoinsCost(assignment.getCoinsCost().toString());
            dto.setDescription(assignment.getDescription());
            dto.setId(assignment.getId().toString());
            dto.setReviewsRequired(assignment.getReviewsRequired().toString());
            dto.setTitle(assignment.getTitle());
            assignmentProfileDtos.add(dto);
        }

        return assignmentProfileDtos;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssignmentCreatePageDto> getAllAssignments() {
        List<Assignment> assignments = assignmentRepository.findAllByOrderByIdAsc();
        List<AssignmentCreatePageDto> allAssignments = new ArrayList<>();
        for (Assignment assignment : assignments) {
            AssignmentCreatePageDto dto = new AssignmentCreatePageDto();
            dto.setId(assignment.getId());
            dto.setTitle(assignment.getTitle());
            dto.setCourse(assignment.getCourse());
            dto.setCoinsCost(assignment.getCoinsCost());
            dto.setCreatedAt(assignment.getCreatedAt());
            dto.setDescription(assignment.getDescription());
            dto.setReviewsRequired(assignment.getReviewsRequired());
            allAssignments.add(dto);
        }
        return allAssignments;
    }

    @Override
    @Transactional
    public void createAssignment(Long userId, Long courseId, String title, String description, Integer reviewsRequired,
            Integer coinsCost) {
        User user = userRepository.findUserById(userId);
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new CourseNotFoundException("Нет курса с ID:" + courseId));
        boolean hasPermission = user.getRoles().stream()
                .anyMatch(role -> UserRoles.TEACHER.equals(role.getName()) ||
                        UserRoles.ADMIN.equals(role.getName()));
        if (!hasPermission) {
            throw new SecurityException("Только преподаватели и администраторы могут создавать задания. " +
                    "Ваша роль: " + user.getRoles().stream()
                            .map(role -> role.getName().name())
                            .collect(Collectors.joining(", ")));
        }

        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Название задания не может быть пустым");
        }

        String trimmedTitle = title.trim();

        boolean assignmentExists = assignmentRepository.existsByTitle(trimmedTitle);
        if (assignmentExists) {
            throw new IllegalArgumentException("Задание с названием '" + trimmedTitle + "' уже существует");
        }

        if (reviewsRequired <= 0 || reviewsRequired > 10) {
            throw new IllegalArgumentException("Не может быть такое количество проверок: " + reviewsRequired);
        }

        if (coinsCost <= 0 || coinsCost > 10) {
            throw new IllegalArgumentException("Стоитмость задания не можеть быть такой: " + coinsCost);
        }

        Assignment assignment = new Assignment();
        assignment.setTitle(title);
        assignment.setDescription(description);
        assignment.setCourse(course);
        assignment.setReviewsRequired(reviewsRequired);
        assignment.setCoinsCost(coinsCost);
        assignmentRepository.save(assignment);
    }

    @Override
    @Transactional
    public void updateAssignment(Long userId, Long assignmentId, Long courseId,
            String title, String description,
            Integer reviewsRequired, Integer coinsCost) {

        User user = userRepository.findUserById(userId);

        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new AssignmentNotFoundException(
                        "Задания с таким ID: " + assignmentId + " не существует"));

        boolean hasPermission = user.getRoles().stream()
                .anyMatch(role -> UserRoles.TEACHER.equals(role.getName()) ||
                        UserRoles.ADMIN.equals(role.getName()));
        if (!hasPermission) {
            throw new SecurityException("Только преподаватели и администраторы могут создавать курсы. " +
                    "Ваша роль: " + user.getRoles().stream()
                            .map(role -> role.getName().name())
                            .collect(Collectors.joining(", ")));
        }

        if (courseId != null) {
            Course course = courseRepository.findById(courseId)
                    .orElseThrow(() -> new CourseNotFoundException("Нет курса с ID:" + courseId));

            assignment.setCourse(course);
        }

        if (title != null) {
            String trimmedTitle = title.trim();

            if (trimmedTitle.isEmpty()) {
                throw new IllegalArgumentException("Название задания не может быть пустым");
            }

            if (!trimmedTitle.equals(assignment.getTitle())) {
                boolean assignmentExists = assignmentRepository.existsByCourseIdAndTitle(
                        assignment.getCourse().getId(), trimmedTitle);

                if (assignmentExists) {
                    throw new IllegalArgumentException("Задание с названием '" + trimmedTitle +
                            "' уже существует в этом курсе");
                }

                assignment.setTitle(trimmedTitle);
            }
        }

        if (description != null) {
            String trimmedDescription = description.trim();

            if (trimmedDescription.isEmpty()) {
                throw new IllegalArgumentException("Описание задания не может быть пустым");
            }

            assignment.setDescription(trimmedDescription);
        }

        if (reviewsRequired != null) {
            if (reviewsRequired < 1 || reviewsRequired > 10) {
                throw new IllegalArgumentException(
                        "Количество проверок должно быть от 1 до 10. Получено: " + reviewsRequired);
            }
            assignment.setReviewsRequired(reviewsRequired);
        }

        if (coinsCost != null) {
            if (coinsCost < 0 || coinsCost > 100) {
                throw new IllegalArgumentException("Стоимость задания должна быть от 0 до 100. Получено: " + coinsCost);
            }
            assignment.setCoinsCost(coinsCost);
        }

        assignment.setUpdatedAt(LocalDateTime.now());
        assignmentRepository.save(assignment);
    }

    @Override
    @Transactional
    public void deleteAssignment(Long userId, Long assignmentId) {

        User user = userRepository.findUserById(userId);

        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new AssignmentNotFoundException(
                        "Задания с таким ID: " + assignmentId + " не существует"));

        boolean hasPermission = user.getRoles().stream()
                .anyMatch(role -> UserRoles.TEACHER.equals(role.getName()) ||
                        UserRoles.ADMIN.equals(role.getName()));
        if (!hasPermission) {
            throw new SecurityException("Только преподаватели и администраторы могут создавать курсы. " +
                    "Ваша роль: " + user.getRoles().stream()
                            .map(role -> role.getName().name())
                            .collect(Collectors.joining(", ")));
        }

        assignmentRepository.delete(assignment);
    }

}
