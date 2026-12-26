package com.storix.domain.domains.readingthread.dto;

public record ReadingThreadStatsByThread(
        Long threadId,
        long memoCount,
        Integer lastEpisode
) {
    public ReadingThreadStats toStats() {
        return new ReadingThreadStats(memoCount, lastEpisode);
    }
}
