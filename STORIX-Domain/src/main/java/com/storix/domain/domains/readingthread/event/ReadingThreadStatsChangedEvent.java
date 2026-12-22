package com.storix.domain.domains.readingthread.event;

public record ReadingThreadStatsChangedEvent(
        Long threadId,
        Long userId
) {
}
