package com.storix.domain.domains.profile.dto;

import com.storix.domain.domains.library.dto.LibraryCounts;
import com.storix.domain.domains.library.dto.StandardLibraryWorksInfo;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.SliceImpl;

import java.util.List;

public record OtherUserLibraryResponse(

        @Schema(description = "서재 공개 여부. false 면 작품 수는 모두 0, result 는 빈 목록")
        boolean isPublic,

        @Schema(description = "전체 필터 작품 수")
        int allCount,

        @Schema(description = "별점 필터 작품 수")
        int totalReviewCount,

        @Schema(description = "읽는 타래 필터 작품 수")
        int readingThreadCount,

        Slice<StandardLibraryWorksInfo> result
) {
    public static OtherUserLibraryResponse ofPublic(LibraryCounts counts, Slice<StandardLibraryWorksInfo> result) {
        return new OtherUserLibraryResponse(true, counts.allCount(), counts.ratingCount(), counts.readingThreadCount(), result);
    }

    public static OtherUserLibraryResponse ofPrivate(Pageable pageable) {
        return new OtherUserLibraryResponse(false, 0, 0, 0, new SliceImpl<>(List.of(), pageable, false));
    }
}
