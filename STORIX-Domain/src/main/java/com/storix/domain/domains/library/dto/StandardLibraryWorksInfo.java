package com.storix.domain.domains.library.dto;

import com.storix.domain.domains.plus.domain.Rating;
import com.storix.domain.domains.readingthread.dto.ReadingThreadStats;
import com.storix.domain.domains.works.domain.AdultContentPolicy;
import com.storix.domain.domains.works.dto.LibraryWorksInfo;

public record StandardLibraryWorksInfo(
        // 작품 정보
        Long worksId,
        String worksName,
        String artistName,
        String thumbnailUrl,
        String worksType,
        String genre,

        // 성인 작품 여부
        boolean isAdultOnly,

        // 요청 유저의 성인 인증이 유효하지 않아 서버가 정보를 가렸는지 여부
        boolean isBlinded,

        // 리뷰 정보. 타래만 있는 작품이면 null
        Long reviewId,
        String rating,

        // 읽는 타래 정보. 리뷰만 있는 작품이면 null
        Long readingThreadId,
        Boolean isThreadPublic,
        // 남의 서재에서 비공개 타래면 true. 메모 수 · 최근 회차를 비운다
        boolean isThreadLocked,
        Long memoCount,
        Integer lastEpisode
) {
    public static StandardLibraryWorksInfo of(
            LibraryWorksInfo worksInfo,
            LibraryWorksRow row,
            boolean excludeAdult,
            boolean isOwner
    ) {
        boolean isAdultOnly = AdultContentPolicy.isAdultOnly(worksInfo.ageClassification());
        boolean isBlinded = isAdultOnly && excludeAdult;
        Rating rating = row.rating();

        return new StandardLibraryWorksInfo(
                // 작품 정보
                worksInfo.worksId(),
                worksInfo.worksName(),
                worksInfo.artistName(),
                isBlinded ? null : worksInfo.thumbnailUrl(),
                worksInfo.worksType() != null ? worksInfo.worksType().getDbValue() : null,
                worksInfo.genre() != null ? worksInfo.genre().getDbValue() : null,
                isAdultOnly,
                isBlinded,

                // 리뷰 정보
                row.reviewId(),
                rating != null ? rating.getDbValue() : null,

                // 메모 수 · 최근 회차는 UseCase 가 캐시에서 채운다
                row.readingThreadId(),
                row.isThreadPublic(),
                !isOwner && Boolean.FALSE.equals(row.isThreadPublic()),
                null,
                null
        );
    }

    public StandardLibraryWorksInfo withThreadStats(ReadingThreadStats stats) {
        if (stats == null || isThreadLocked) {
            return this;
        }
        return new StandardLibraryWorksInfo(
                worksId,
                worksName,
                artistName,
                thumbnailUrl,
                worksType,
                genre,
                isAdultOnly,
                isBlinded,
                reviewId,
                rating,
                readingThreadId,
                isThreadPublic,
                isThreadLocked,
                stats.memoCount(),
                stats.lastEpisode()
        );
    }
}
