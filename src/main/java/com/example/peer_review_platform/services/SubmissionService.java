package com.example.peer_review_platform.services;

import java.io.IOException;
import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.peer_review_platform.dtos.CodeFeedDto;
import com.example.peer_review_platform.dtos.SubmissionCreateDto;

@Service
public interface SubmissionService {

    List<SubmissionCreateDto> createSubmission(Long userId, Long assignmentId, MultipartFile file) throws IOException;

    List<CodeFeedDto> getCodeFeedForUser(Long userId);

    Resource loadFile(String filename) throws IOException;

}
