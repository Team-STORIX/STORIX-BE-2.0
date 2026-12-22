package com.storix.domain.domains.library.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

// 기본순(LATEST) 기준 일시는 필터마다 다르다. LibraryWorksQueryRepository 참고
@Getter
@RequiredArgsConstructor
public enum LibrarySortType {

    LATEST("기본순"),
    DESC_RATING("별점 높은 순"),
    ASC_RATING("별점 낮은 순");

    private final String description;
}
