package com.storix.domain.domains.library.dto;

import com.storix.domain.domains.plus.domain.Rating;

// 서재 작품 한 줄. 리뷰 · 타래 중 없는 쪽은 null
public record LibraryWorksRow(
        Long worksId,
        Long reviewId,
        Rating rating,
        Long readingThreadId,
        Boolean isThreadPublic
) {
}
