package com.example.peer_review_platform.controllers;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.peer_review_platform.dtos.CommentDto;
import com.example.peer_review_platform.services.CommentService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/users")
@RequiredArgsConstructor
public class CommentsController {

    private final CommentService commentService;
    
    @PostMapping("/create-comment")
    public String addComment(@RequestParam Long codeId, @RequestParam String comment, Principal principal, RedirectAttributes redirectAttributes) {
        try {
            CommentDto commentDto = commentService.createComment(codeId, comment, principal.getName());

            redirectAttributes.addFlashAttribute("success", "Комментарий успешно добавлен!");
            redirectAttributes.addFlashAttribute("newComment", commentDto);

            return "redirect:/";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/";
        }
    }

}
