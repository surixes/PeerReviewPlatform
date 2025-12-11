package com.example.peer_review_platform.controllers;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.peer_review_platform.dtos.AssignmentCreatePageDto;
import com.example.peer_review_platform.dtos.CourseStudentDto;
import com.example.peer_review_platform.dtos.CoursesCreatePageDto;
import com.example.peer_review_platform.dtos.UserProfileDto;
import com.example.peer_review_platform.models.entities.User;
import com.example.peer_review_platform.repositories.UserRepository;
import com.example.peer_review_platform.services.AssignmentService;
import com.example.peer_review_platform.services.CourseMemberShipService;
import com.example.peer_review_platform.services.CourseService;
import com.example.peer_review_platform.services.UserService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/create")
@RequiredArgsConstructor
public class CreateContentController {

    private final UserRepository userRepository;
    private final UserService userService;
    private final CourseService courseService;
    private final AssignmentService assignmentService;
    private final CourseMemberShipService courseMemberShipService;

    @GetMapping("/course")
    public String getPageForCourses(@AuthenticationPrincipal UserDetails userDetails,
            Model model) {
        String username = userDetails.getUsername();
        User user = userRepository.findUserByUsername(username);
        UserProfileDto currentUser = userService.getUserDataForProfilePage(user.getId());
        model.addAttribute("user", currentUser);

        CoursesCreatePageDto courses = courseService.getAllCourses();
        model.addAttribute("courses", courses);

        return "create-course";
    }

    @PostMapping("/course/create")
    public String createCourses(@AuthenticationPrincipal UserDetails userDetails,
            @RequestParam("title") String title) {
        String username = userDetails.getUsername();
        User user = userRepository.findByUsername(
                username)
                .orElseThrow(() -> new UsernameNotFoundException(username + " was not found!"));
        courseService.createCourse(user.getId(), title);

        return "redirect:/create/course";
    }

    @PostMapping("/course/update/{courseId}")
    public String updateCourses(@AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long courseId,
            @RequestParam("title") String title) {
        String username = userDetails.getUsername();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException(username + " was not found!"));

        courseService.updateCourse(user.getId(), courseId, title);

        return "redirect:/create/course";
    }

    @PostMapping("/course/delete/{courseId}")
    public String deleteCourses(@AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long courseId) {
        String username = userDetails.getUsername();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException(username + " was not found!"));
        courseService.deleteCourse(user.getId(), courseId);

        return "redirect:/create/course";
    }

    @GetMapping("/assignment")
    public String getAssignmentsForPage(@AuthenticationPrincipal UserDetails userDetails,
            Model model) {
        String username = userDetails.getUsername();
        User user = userRepository.findUserByUsername(username);
        UserProfileDto currentUser = userService.getUserDataForProfilePage(user.getId());
        model.addAttribute("user", currentUser);

        CoursesCreatePageDto courses = courseService.getAllCourses();
        model.addAttribute("courses", courses.getCourses());

        List<AssignmentCreatePageDto> assignments = assignmentService.getAllAssignments();
        model.addAttribute("assignments", assignments);

        return "create-assignment";
    }

    @PostMapping("/assignment/create")
    public String createAssignment(@AuthenticationPrincipal UserDetails userDetails,
            @RequestParam("courseId") Long courseId,
            @RequestParam("title") String title,
            @RequestParam("description") String description,
            @RequestParam("reviewsRequired") Integer reviewsRequired,
            @RequestParam("coinsCost") Integer coinsCost) {

        String username = userDetails.getUsername();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException(username + " was not found!"));

        assignmentService.createAssignment(user.getId(), courseId, title, description, reviewsRequired, coinsCost);
        return "redirect:/create/assignment";
    }

    @PostMapping("/assignment/update/{assignmentId}")
    public String updateAssignment(@AuthenticationPrincipal UserDetails userDetails,
            @PathVariable("assignmentId") Long assignmentId,
            @RequestParam("courseId") Long courseId,
            @RequestParam("title") String title,
            @RequestParam("description") String description,
            @RequestParam("reviewsRequired") Integer reviewsRequired,
            @RequestParam("coinsCost") Integer coinsCost) {

        String username = userDetails.getUsername();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException(username + " was not found!"));

        assignmentService.updateAssignment(user.getId(), assignmentId, courseId, title, description, reviewsRequired,
                coinsCost);
        return "redirect:/create/assignment";
    }

    @PostMapping("/assignment/delete/{assignmentId}")
    public String createAssignment(@AuthenticationPrincipal UserDetails userDetails,
            @PathVariable("assignmentId") Long assignmentId) {

        String username = userDetails.getUsername();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException(username + " was not found!"));

        assignmentService.deleteAssignment(user.getId(), assignmentId);
        return "redirect:/create/assignment";
    }

    @GetMapping("/course-membership")
    public String getMembershipForPage(@AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(value = "courseId", required = false) Long courseId,
            @RequestParam(value = "search", required = false) String searchQuery,
            Model model) {
        String username = userDetails.getUsername();
        User user = userRepository.findUserByUsername(username);
        UserProfileDto currentUser = userService.getUserDataForProfilePage(user.getId());
        model.addAttribute("user", currentUser);

        CoursesCreatePageDto courses = courseService.getAllCourses();
        model.addAttribute("courses", courses);

        if (courseId != null) {
            model.addAttribute("selectedCourseId", courseId);

            List<CourseStudentDto> courseStudents = courseMemberShipService.getStudentsByCourseId(courseId, user.getId());
            model.addAttribute("courseStudents", courseStudents);

            if (searchQuery != null && !searchQuery.trim().isEmpty()) {
                List<User> searchResults = userRepository.searchStudents(searchQuery.trim());
                model.addAttribute("searchResults", searchResults);
                model.addAttribute("searchQuery", searchQuery);
            }
        }

        return "create-membership";
    }

    @PostMapping("/course-membership/add")
    public String addMemberInCourse(@AuthenticationPrincipal UserDetails userDetails,
            @RequestParam("courseId") Long courseId, @RequestParam("studentId") Long studentId) {
        String username = userDetails.getUsername();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException(username + " was not found!"));

        courseMemberShipService.addMemberInCourse(user.getId(), courseId, studentId);
        return "redirect:/create/course-membership";     
    }

    @PostMapping("/course-membership/remove")
    public String deleteMemberFromCourse(@AuthenticationPrincipal UserDetails userDetails,
            @RequestParam("courseId") Long courseId, @RequestParam("studentId") Long studentId) {
        String username = userDetails.getUsername();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException(username + " was not found!"));

        courseMemberShipService.deleteMemberFromCourse(user.getId(), courseId, studentId);
        return "redirect:/create/course-membership";
    }
}
