package com.storix.domain.domains.readingthread.dto;

import com.storix.domain.domains.readingthread.domain.ReadingThread;

import java.time.LocalDateTime;

public record ReadingThreadInfo(
        Long threadId,
        Long userId,
        Long worksId,
        boolean isPublic,
        LocalDateTime startedAt
) {
    // 비공개 타래는 주인만 본다. 서재 공개 여부는 따로 확인한다
    public boolean isHiddenFrom(Long viewerId) {
        return !isPublic && !userId.equals(viewerId);
    }

    public static ReadingThreadInfo from(ReadingThread thread) {
        return new ReadingThreadInfo(
                thread.getId(),
                thread.getUserId(),
                thread.getWorksId(),
                thread.isPublic(),
                thread.getCreatedAt()
        );
    }
}
