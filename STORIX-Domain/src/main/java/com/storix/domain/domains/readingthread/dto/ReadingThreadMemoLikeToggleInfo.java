package com.storix.domain.domains.readingthread.dto;

public record ReadingThreadMemoLikeToggleInfo(
        Long memoId,
        boolean isLiked,
        long likeCount
) {
}
