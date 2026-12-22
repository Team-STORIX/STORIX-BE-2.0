package com.storix.api.domain.readingthread.controller.dto;

import com.storix.domain.domains.plus.dto.SliceReviewInfo;
import com.storix.domain.domains.readingthread.dto.ReadingThreadInfo;
import com.storix.domain.domains.readingthread.dto.ReadingThreadStats;
import com.storix.domain.domains.works.dto.WorksHeaderInfo;

import java.time.LocalDateTime;

public record ReadingThreadResponse(
        Long threadId,
        Long userId,
        WorksHeaderInfo works,
        boolean isPublic,
        // 남의 비공개 타래면 true. 메모 수 · 최근 회차를 비운다
        boolean isLocked,
        Long memoCount,
        Integer lastEpisode,
        // 보는 사람이 이 작품에 남긴 가장 높은 회차. 타래가 없으면 null
        Integer myLastEpisode,
        LocalDateTime startedAt,
        ReadingThreadReviewResponse review
) {
    public static ReadingThreadResponse of(
            ReadingThreadInfo thread,
            Long viewerId,
            ReadingThreadStats stats,
            ReadingThreadStats myStats,
            WorksHeaderInfo works,
            SliceReviewInfo review
    ) {
        boolean isLocked = thread.isHiddenFrom(viewerId);
        return new ReadingThreadResponse(
                thread.threadId(),
                thread.userId(),
                works,
                thread.isPublic(),
                isLocked,
                isLocked ? null : stats.memoCount(),
                isLocked ? null : stats.lastEpisode(),
                myStats != null ? myStats.lastEpisode() : null,
                thread.startedAt(),
                ReadingThreadReviewResponse.from(review)
        );
    }
}
