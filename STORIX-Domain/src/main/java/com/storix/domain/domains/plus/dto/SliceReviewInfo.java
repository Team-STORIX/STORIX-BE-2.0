package com.storix.domain.domains.plus.dto;

import com.storix.domain.domains.plus.domain.Rating;

import java.time.LocalDateTime;

public record SliceReviewInfo(
        Long userId,
        Long reviewId,
        boolean isSpoiler,
        String spoilerScript,
        String content,
        Rating rating,
        int likeCount,
        LocalDateTime createdAt
) {
}
