package com.storix.domain.domains.library.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.data.domain.Slice;

public record LibraryWrapperDto <T> (
        @Schema(description = "전체 필터 작품 수")
        int allCount,

        @Schema(description = "별점 필터 작품 수")
        int totalReviewCount,

        @Schema(description = "읽는 타래 필터 작품 수")
        int readingThreadCount,

        Slice<T> result
) {
    public static <T> LibraryWrapperDto<T> of(LibraryCounts counts, Slice<T> result) {
        return new LibraryWrapperDto<>(counts.allCount(), counts.ratingCount(), counts.readingThreadCount(), result);
    }
}
