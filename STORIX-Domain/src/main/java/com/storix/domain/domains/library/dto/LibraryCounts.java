package com.storix.domain.domains.library.dto;

public record LibraryCounts(
        int allCount,
        int ratingCount,
        int readingThreadCount
) {
    public static final LibraryCounts EMPTY = new LibraryCounts(0, 0, 0);
}
