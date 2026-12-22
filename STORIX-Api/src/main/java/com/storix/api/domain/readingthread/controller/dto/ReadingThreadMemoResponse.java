package com.storix.api.domain.readingthread.controller.dto;

import com.storix.domain.domains.readingthread.dto.ReadingThreadMemoInfo;

import java.time.LocalDateTime;

public record ReadingThreadMemoResponse(
        Long memoId,
        int episode,
        String content,
        LocalDateTime createdAt,
        long likeCount,
        boolean isLiked
) {
    public static ReadingThreadMemoResponse of(ReadingThreadMemoInfo memo, long likeCount, boolean isLiked) {
        return new ReadingThreadMemoResponse(
                memo.memoId(),
                memo.episode(),
                memo.content(),
                memo.createdAt(),
                likeCount,
                isLiked
        );
    }
}
