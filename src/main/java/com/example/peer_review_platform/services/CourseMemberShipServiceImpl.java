package com.example.peer_review_platform.services;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.peer_review_platform.dtos.CourseStudentDto;
import com.example.peer_review_platform.models.entities.Course;
import com.example.peer_review_platform.models.entities.CourseMembership;
import com.example.peer_review_platform.models.entities.User;
import com.example.peer_review_platform.models.enums.UserRoles;
import com.example.peer_review_platform.models.exceptions.CourseNotFoundException;
import com.example.peer_review_platform.models.exceptions.UserNotFoundException;
import com.example.peer_review_platform.repositories.CourseMembershipRepository;
import com.example.peer_review_platform.repositories.CourseRepository;
import com.example.peer_review_platform.repositories.UserRepository;

import jakarta.persistence.EntityExistsException;
import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class CourseMemberShipServiceImpl implements CourseMemberShipService {

    private final CourseRepository courseRepository;
    private final CourseMembershipRepository courseMembershipRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public List<CourseStudentDto> getStudentsByCourseId(Long courseId, Long userId) {
        User userr = userRepository.findUserById(userId);
        boolean hasPermission = userr.getRoles().stream()
                .anyMatch(role -> UserRoles.TEACHER.equals(role.getName()) ||
                        UserRoles.ADMIN.equals(role.getName()));
        if (!hasPermission) {
            throw new SecurityException("Только преподаватели и администраторы могут создавать курсы. " +
                    "Ваша роль: " + userr.getRoles().stream()
                            .map(role -> role.getName().name())
                            .collect(Collectors.joining(", ")));
        }
        List<User> users = courseMembershipRepository.findUsersByCourseId(courseId);
        Course couse = courseRepository.findById(courseId)
                .orElseThrow(() -> new CourseNotFoundException("Нет курса с таким ID: " + courseId));
        List<CourseStudentDto> dto = new ArrayList<>();
        for (User user : users) {
            CourseStudentDto courseStudentsDto = new CourseStudentDto();
            courseStudentsDto.setId(user.getId());
            courseStudentsDto.setFullName(user.getFullName());
            courseStudentsDto.setEmail(user.getEmail());
            courseStudentsDto.setUsername(user.getUsername());
            courseStudentsDto.setCoins(user.getCoins());
            courseStudentsDto.setJoinedAt(couse.getCreatedAt());
            dto.add(courseStudentsDto);
        }
        return dto;
    }

    @Override
    @Transactional
    public void addMemberInCourse(Long userId, Long courseId, Long studentId) {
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

        boolean inCourse = courseMembershipRepository.existsByCourseIdAndStudentId(courseId, studentId);
        if (inCourse) {
            throw new EntityExistsException("Пользователь с ID: " + studentId + " на курсе с ID: " + courseId);
        }

        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new UserNotFoundException("Нет пользователя с ID: " + userId));
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new CourseNotFoundException("Нет курса с ID: " + courseId));
        
        CourseMembership courseMembership = new CourseMembership();
        courseMembership.setCourse(course);
        courseMembership.setUser(student);
        courseMembershipRepository.save(courseMembership);
    }

    @Override
    @Transactional
    public void deleteMemberFromCourse(Long userId, Long courseId, Long studentId) {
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

        boolean inCourse = courseMembershipRepository.existsByCourseIdAndStudentId(courseId, studentId);
        if (!inCourse) {
            throw new EntityExistsException("Пользователь с ID: " + studentId + " уже не на курсе с ID: " + courseId);
        }

        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new UserNotFoundException("Нет пользователя с ID: " + userId));
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new CourseNotFoundException("Нет курса с ID: " + courseId));

        CourseMembership courseMembership = courseMembershipRepository.findByCourseAndUser(course, student);
        courseMembershipRepository.delete(courseMembership);
    }
}
