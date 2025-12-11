package com.example.peer_review_platform.controllers;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.peer_review_platform.dtos.AssignedReviewsMainPage;
import com.example.peer_review_platform.dtos.CodeFeedDto;
import com.example.peer_review_platform.dtos.MyReviewsMainPageDto;
import com.example.peer_review_platform.dtos.PendingReviewsMainPageDto;
import com.example.peer_review_platform.dtos.UserDto;
import com.example.peer_review_platform.services.ReviewService;
import com.example.peer_review_platform.services.SubmissionService;
import com.example.peer_review_platform.services.UserService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Controller
@RequiredArgsConstructor
public class HomeController {

    private final ReviewService reviewService;
    private final UserService userService;
    private final SubmissionService submissionService;

    @GetMapping("/")
    public String homePage(@AuthenticationPrincipal User securityUser,
            Model model) {
        log.debug("Отображение главной страницы");
        if (securityUser == null) {
            return "redirect:/user/login";
        } else {
            String username = securityUser.getUsername();
            UserDto currentUser = userService.getUserByUsername(username);
            model.addAttribute("user", currentUser);
            try {
                List<PendingReviewsMainPageDto> pendingReviews = reviewService.getAssignedToReviewSubmissionsForUser(currentUser.getId());
                List<AssignedReviewsMainPage> assignedReviews = reviewService.getPendingReviewsForAssignedSubmissionForUser(currentUser.getId());
                List<MyReviewsMainPageDto> completedReviews = reviewService.getCompletedReviewsForUser(currentUser.getId());

                model.addAttribute("assignedReviews", assignedReviews.isEmpty() ? null : assignedReviews.get(0));
                model.addAttribute("pendingReviews", pendingReviews);
                model.addAttribute("myReviews", completedReviews);
                log.debug("Reviews loaded: assigned={}, pending={}, completed={}",
                        assignedReviews.size(), pendingReviews.size(), completedReviews.size());
            } catch (Exception e) {
                log.error("Ошибка при загрузке reviews", e);
                model.addAttribute("assignedReviews", null);
                model.addAttribute("pendingReviews", List.of());
                model.addAttribute("myReviews", List.of());
            }

            try {
                log.debug("HomeController: calling submissionService.getCodeFeedForUser for userId={}",
                        currentUser.getId());
                List<CodeFeedDto> codeFeed = submissionService.getCodeFeedForUser(currentUser.getId());
                log.debug("HomeController: codeFeed returned size={}", codeFeed == null ? 0 : codeFeed.size());
                model.addAttribute("codeFeed", codeFeed == null ? List.of() : codeFeed);
            } catch (Exception e) {
                log.error("Ошибка при загрузке codeFeed", e);
                model.addAttribute("codeFeed", List.of());
            }

            return "index";
        }
    }
}
