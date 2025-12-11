package com.example.peer_review_platform.controllers;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.peer_review_platform.dtos.AssignmentProfileDto;
import com.example.peer_review_platform.dtos.CompletedReviewsProfileDto;
import com.example.peer_review_platform.dtos.ReviewProfileDto;
import com.example.peer_review_platform.dtos.UserProfileDto;
import com.example.peer_review_platform.models.entities.User;
import com.example.peer_review_platform.repositories.UserRepository;
import com.example.peer_review_platform.services.AssignmentService;
import com.example.peer_review_platform.services.ReviewService;
import com.example.peer_review_platform.services.UserService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Controller
@RequestMapping("/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final UserService userService;
    private final UserRepository userRepository;
    private final AssignmentService assignmentService;
    private final ReviewService reviewService;
    
    @GetMapping("/assignments")
    public String profileTasksPage(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        String username = userDetails.getUsername();
        User user = userRepository.findUserByUsername(username);
        UserProfileDto currentUser = userService.getUserDataForProfilePage(user.getId());
        model.addAttribute("user", currentUser);

        List<AssignmentProfileDto> usersAssignment = assignmentService.getUsersAssignments(user.getId());
        model.addAttribute("assignments", usersAssignment);

        return "profile-tasks";
    }

    @GetMapping("/reviews")
    public String profileReviewPage(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        String username = userDetails.getUsername();
        User user = userRepository.findUserByUsername(username);
        UserProfileDto currentUser = userService.getUserDataForProfilePage(user.getId());
        model.addAttribute("user", currentUser);

        List<ReviewProfileDto> reviewProfileDtos = reviewService.getAssignedReviewsForUser(user.getId());
        model.addAttribute("assignedReviews", reviewProfileDtos);

        return "profile-reviews";
    }

    @GetMapping("/done")
    public String profileDonePage(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        String username = userDetails.getUsername();
        User user = userRepository.findUserByUsername(username);
        UserProfileDto currentUser = userService.getUserDataForProfilePage(user.getId());
        model.addAttribute("user", currentUser);

        List<CompletedReviewsProfileDto> completedReviewsProfileDtos = reviewService
                .getCompletedReviewsForProfile(user.getId());
        model.addAttribute("mySubmissions", completedReviewsProfileDtos);

        return "profile-completed";
    }
}
