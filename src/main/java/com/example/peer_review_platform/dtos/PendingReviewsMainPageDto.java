package com.example.peer_review_platform.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PendingReviewsMainPageDto {
    private String code;
    private String reviewer;
    private String status;
}
