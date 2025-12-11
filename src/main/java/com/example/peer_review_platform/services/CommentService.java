package com.example.peer_review_platform.services;

import org.springframework.stereotype.Service;

import com.example.peer_review_platform.dtos.CommentDto;

@Service
public interface CommentService {

    CommentDto createComment(Long reviewId, String content, String username);
    
}