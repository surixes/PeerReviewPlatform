package com.example.peer_review_platform.dtos;

import lombok.Data;

@Data
public class CommentDto {
    private Long id;
    private Long authorId;
    private String author;
    private String text;
    private String time;
}
