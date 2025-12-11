package com.example.peer_review_platform.controllers;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.peer_review_platform.dtos.ReviewDataForReviewPageDto;
import com.example.peer_review_platform.dtos.ReviewSubmissionDto;
import com.example.peer_review_platform.dtos.UserProfileDto;
import com.example.peer_review_platform.models.entities.User;
import com.example.peer_review_platform.repositories.UserRepository;
import com.example.peer_review_platform.services.ReviewService;
import com.example.peer_review_platform.services.UserService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;
    private final UserRepository userRepository;
    private final UserService userService;

    @GetMapping("/{reviewId}")
    // @PreAuthorize("@reviewSecurityService.canAccessReview(#reviewId,
    // authentication)")
    public String getReviewPageForUser(@AuthenticationPrincipal UserDetails userDetails, @PathVariable Long reviewId,
            Model model) {

        if (!reviewService.canSubmitReview(reviewId, userDetails.getUsername())) {
            return "redirect:/access-denied";
        }

        String username = userDetails.getUsername();
        User user = userRepository.findUserByUsername(username);
        UserProfileDto currentUser = userService.getUserDataForProfilePage(user.getId());
        model.addAttribute("user", currentUser);

        ReviewDataForReviewPageDto review = reviewService.getReviewDataForReview(reviewId);
        model.addAttribute("review", review);
        return "review";
    }

    @PostMapping("/{reviewId}/submit")
    // @PreAuthorize("@reviewSecurityService.canAccessReview(#reviewId,
    // authentication)")
    public String sendReview(@AuthenticationPrincipal UserDetails userDetails,
            @ModelAttribute ReviewSubmissionDto submissionDto, @PathVariable Long reviewId,
            RedirectAttributes redirectAttributes) {
        try {
            if (!reviewService.canSubmitReview(reviewId, userDetails.getUsername())) {
                redirectAttributes.addFlashAttribute("errorMessage",
                        "Невозможно отправить проверку. Возможно, проверка уже завершена или задание заблокировано.");
                return "redirect:/reviews/" + reviewId;
            }
            reviewService.submitReview(reviewId, submissionDto, userDetails.getUsername());

            redirectAttributes.addFlashAttribute("successMessage", "Проверка успешно отправлена!");
            return "redirect:/profile/reviews";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка при отправке: " + e.getMessage());
            return "redirect:/reviews/" + reviewId;
        }
    }
}
