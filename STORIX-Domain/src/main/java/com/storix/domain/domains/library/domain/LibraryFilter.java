package com.storix.domain.domains.library.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum LibraryFilter {

    ALL("전체"),
    RATING("별점"),
    READING_THREAD("읽는 타래");

    private final String description;
}
