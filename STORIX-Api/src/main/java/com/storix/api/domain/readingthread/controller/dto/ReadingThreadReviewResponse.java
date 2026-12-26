package com.storix.api.domain.readingthread.controller.dto;

import com.storix.domain.domains.plus.dto.SliceReviewInfo;

import java.time.LocalDateTime;

public record ReadingThreadReviewResponse(
        Long reviewId,
        String rating,
        String content,
        boolean isSpoiler,
        String spoilerScript,
        int likeCount,
        LocalDateTime createdAt
) {
    // 리뷰가 없으면 null
    public static ReadingThreadReviewResponse from(SliceReviewInfo review) {
        if (review == null) {
            return null;
        }
        return new ReadingThreadReviewResponse(
                review.reviewId(),
                review.rating() != null ? review.rating().getDbValue() : null,
                review.content(),
                review.isSpoiler(),
                review.spoilerScript(),
                review.likeCount(),
                review.createdAt()
        );
    }
}
