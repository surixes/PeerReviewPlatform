package com.example.peer_review_platform.controllers;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.peer_review_platform.models.entities.User;
import com.example.peer_review_platform.models.exceptions.AlreadySubmittedException;
import com.example.peer_review_platform.models.exceptions.AssignmentNotFoundException;
import com.example.peer_review_platform.models.exceptions.InsufficientCoinsException;
import com.example.peer_review_platform.repositories.UserRepository;
import com.example.peer_review_platform.services.SubmissionService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/submissions")
@RequiredArgsConstructor
public class SubmissionController {

    private final UserRepository userRepository;
    private final SubmissionService submissionService;

    @PostMapping("/create")
    public String createSubmission(@RequestParam("assignmentId") Long assignmentId,
                                    @RequestParam("file") MultipartFile file,
                                    @AuthenticationPrincipal UserDetails userDetails,
                                    RedirectAttributes redirectAttributes) {

        try {
            User user = userRepository.findUserByUsername(userDetails.getUsername());
            submissionService.createSubmission(user.getId(), assignmentId, file);
            redirectAttributes.addFlashAttribute("success", "Решение успешно загружено и отправлено на проверку!");
      } catch (InsufficientCoinsException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            redirectAttributes.addFlashAttribute("errorType", "coins");
            
        } catch (AlreadySubmittedException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            redirectAttributes.addFlashAttribute("errorType", "duplicate");
            
        } catch (AssignmentNotFoundException e) {
            redirectAttributes.addFlashAttribute("error", "Задание не найдено");
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при загрузке решения: " + e.getMessage());
        }
        
        return "redirect:/profile/assignments";
    }
}
