package com.storix.api.domain.library.usecase;

import com.storix.api.domain.readingthread.helper.ReadingThreadStatsReadHelper;
import com.storix.common.annotation.UseCase;
import com.storix.common.code.SuccessCode;
import com.storix.common.payload.CustomResponse;
import com.storix.domain.domains.library.domain.LibraryFilter;
import com.storix.domain.domains.library.domain.LibrarySortType;
import com.storix.domain.domains.library.dto.LibraryCounts;
import com.storix.domain.domains.library.dto.LibraryWrapperDto;
import com.storix.domain.domains.library.dto.StandardLibraryWorksInfo;
import com.storix.domain.domains.library.service.LibraryCountCacheHelper;
import com.storix.domain.domains.library.service.LibraryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;

@UseCase
@RequiredArgsConstructor
public class LibraryUseCase {

    private final LibraryService libraryService;
    private final LibraryCountCacheHelper libraryCountCacheHelper;
    private final ReadingThreadStatsReadHelper readingThreadStatsReadHelper;

    // 내 서재 작품 목록. 리뷰 · 읽는 타래를 작품 기준으로 합친다
    public CustomResponse<LibraryWrapperDto<StandardLibraryWorksInfo>> getLibraryWorks(
            Long userId, LibraryFilter filter, LibrarySortType sort, Pageable pageable) {

        LibraryCounts counts = libraryCountCacheHelper.findCounts(userId);
        if (counts == null) {
            counts = libraryService.getCounts(userId);
            libraryCountCacheHelper.saveCounts(userId, counts);
        }
        Slice<StandardLibraryWorksInfo> works = readingThreadStatsReadHelper.fillStats(
                libraryService.getLibraryWorksInfo(userId, userId, filter, sort, pageable));

        return CustomResponse.onSuccess(SuccessCode.LIBRARY_WORKS_LOAD_SUCCESS, LibraryWrapperDto.of(counts, works));
    }

}
