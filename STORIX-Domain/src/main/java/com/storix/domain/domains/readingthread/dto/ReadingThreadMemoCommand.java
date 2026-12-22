package com.storix.domain.domains.readingthread.dto;


// 작성 · 수정 공용. 작성이면 worksId, 수정이면 memoId 를 쓴다. isPublic 은 타래를 처음 만들 때만 쓴다
public record ReadingThreadMemoCommand(
        Long userId,
        Long targetId,
        int episode,
        String content,
        boolean isPublic
) {
}
