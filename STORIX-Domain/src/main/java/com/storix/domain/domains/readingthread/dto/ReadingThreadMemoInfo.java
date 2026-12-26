package com.storix.domain.domains.readingthread.dto;

import com.storix.domain.domains.readingthread.domain.ReadingThreadMemo;

import java.time.LocalDateTime;

public record ReadingThreadMemoInfo(
        Long memoId,
        int episode,
        String content,
        LocalDateTime createdAt
) {
    public static ReadingThreadMemoInfo from(ReadingThreadMemo memo) {
        return new ReadingThreadMemoInfo(
                memo.getId(),
                memo.getEpisode(),
                memo.getContent(),
                memo.getCreatedAt()
        );
    }
}
