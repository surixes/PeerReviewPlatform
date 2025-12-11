package com.example.peer_review_platform.dtos;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CodeFeedDto {
    private Long id;
    private String reviewer;
    private String posted;
    private String code;
    private List<CommentDto> comments;
}
