package com.example.peer_review_platform.services;

import java.time.LocalTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.peer_review_platform.dtos.CommentDto;
import com.example.peer_review_platform.models.entities.PublicComment;
import com.example.peer_review_platform.models.entities.Submission;
import com.example.peer_review_platform.models.entities.User;
import com.example.peer_review_platform.models.exceptions.ToManyLongCommentException;
import com.example.peer_review_platform.repositories.PublicCommentRepository;
import com.example.peer_review_platform.repositories.SubmissionRepository;
import com.example.peer_review_platform.repositories.UserRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final SubmissionRepository submissionRepository;
    private final PublicCommentRepository publicCommentRepository;
    private final UserRepository userRepository;
    private final LocalTime now = LocalTime.now();

    @Override
    @Transactional
    public CommentDto createComment(Long submissionId, String content, String username) {
        if (content.length() > 1000) {
            throw new ToManyLongCommentException("Слишком длинный комментарий");
        }

        if (content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException("Комментарий не может быть пустым");
        }

        Submission submission = submissionRepository.findById(submissionId);
        if (submission == null) {
            throw new EntityNotFoundException(String.format("Проекта с ID %d не найдено", submissionId));
        }

        User author = userRepository.findUserByUsername(username);

        PublicComment publicComment = new PublicComment(submission, author, content.trim());
        publicCommentRepository.save(publicComment);

        CommentDto comment = new CommentDto();
        comment.setAuthorId(author.getId());
        comment.setAuthor(username);
        comment.setText(content);
        comment.setId(submissionId);
        comment.setTime(now.toString());
        return comment;
    }
    
}
