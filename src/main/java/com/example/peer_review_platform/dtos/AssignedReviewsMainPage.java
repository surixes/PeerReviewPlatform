package com.example.peer_review_platform.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AssignedReviewsMainPage {
    private String code;
    private String author;
    private String status;
}
