package com.storix.api.domain.library.controller;

import com.storix.api.domain.library.usecase.LibrarySearchUseCase;
import com.storix.api.domain.library.usecase.LibraryUseCase;
import com.storix.domain.domains.library.domain.LibraryFilter;
import com.storix.domain.domains.library.domain.LibrarySortType;
import com.storix.domain.domains.library.dto.LibraryWrapperDto;
import com.storix.domain.domains.library.dto.StandardLibraryWorksInfo;
import com.storix.domain.domains.search.dto.RecentResponseDto;
import com.storix.domain.domains.user.adaptor.AuthUserDetails;
import com.storix.common.payload.CustomResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/library")
@RequiredArgsConstructor
@Tag(name = "서재", description = "서재 관련 API")
public class LibraryController {

    private final LibraryUseCase libraryUseCase;
    private final LibrarySearchUseCase librarySearchUseCase;

    @Operation(summary = "내 서재 작품 조회", description = "별점 · 리뷰나 읽는 타래를 남긴 작품을 10개씩 내려주는 무한스크롤 api 입니다.   \n" +
            "- filter: ALL(전체) · RATING(별점) · READING_THREAD(읽는 타래). 기본 ALL   \n" +
            "- sort LATEST(기본순) 기준 일시: 전체는 리뷰 본문이 있으면 리뷰 등록일시와 최신 메모 추가일시 중 더 최근, 별점만 있으면 최신 메모 추가일시. 별점은 리뷰 등록일시, 읽는 타래는 최신 메모 추가일시   \n" +
            "- 별점순은 별점 없는 작품을 맨 뒤에 두고, 별점이 같거나 없는 작품끼리는 그 필터의 기본순을 따릅니다   \n" +
            "- 리뷰가 없으면 reviewId · rating 이 null, 타래가 없으면 readingThreadId · isThreadPublic · memoCount · lastEpisode 가 null   \n" +
            "- isThreadPublic 은 타래 공개 여부, isThreadLocked 는 남의 서재에서 비공개 타래일 때 true(이때 memoCount · lastEpisode 는 null, 잠금 표시용)   \n" +
            "- allCount · totalReviewCount · readingThreadCount 는 필터별 작품 수입니다")
    @GetMapping("/review")
    public ResponseEntity<CustomResponse<LibraryWrapperDto<StandardLibraryWorksInfo>>> getLibraryWorks(
            @AuthenticationPrincipal AuthUserDetails authUserDetails,
            @RequestParam(defaultValue = "ALL") LibraryFilter filter,
            @RequestParam(defaultValue = "LATEST") LibrarySortType sort,
            @RequestParam(defaultValue = "0") int page
    ) {
        Pageable pageable = PageRequest.of(page, 10);
        return ResponseEntity.ok()
                .body(libraryUseCase.getLibraryWorks(authUserDetails.getUserId(), filter, sort, pageable));
    }

    @Operation(summary = "서재 내 작품 검색", description = "서재 내 작품(별점 · 리뷰나 읽는 타래를 남긴 작품)을 검색하는 api 입니다. 무한스크롤 형식입니다.")
    @GetMapping("/search/works")
    public ResponseEntity<CustomResponse<Slice<StandardLibraryWorksInfo>>> searchLibraryWorks(
            @AuthenticationPrincipal AuthUserDetails authUserDetails,
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page
    ) {
        Pageable pageable = PageRequest.of(page, 10);
        return ResponseEntity.ok()
                .body(librarySearchUseCase.searchWorks(authUserDetails.getUserId(), keyword, pageable));
    }

    @Operation(summary = "최근 검색어 조회")
    @GetMapping("/search/recent")
    public ResponseEntity<CustomResponse<RecentResponseDto>> getRecentSearch(
            @AuthenticationPrincipal AuthUserDetails authUserDetails
    ) {
        return ResponseEntity.ok()
                .body(librarySearchUseCase.getRecentKeywords(authUserDetails.getUserId()));
    }

    @Operation(summary = "최근 검색어 삭제")
    @DeleteMapping("/search/recent")
    public ResponseEntity<CustomResponse<Void>> deleteRecentSearch(
            @AuthenticationPrincipal AuthUserDetails authUserDetails,
            @RequestParam String keyword
    ) {
        return ResponseEntity.ok()
                .body(librarySearchUseCase.deleteRecentKeyword(authUserDetails.getUserId(), keyword));
    }

}
