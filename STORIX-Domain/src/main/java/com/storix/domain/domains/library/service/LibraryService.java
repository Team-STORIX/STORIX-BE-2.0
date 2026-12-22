package com.storix.domain.domains.library.service;

import com.storix.domain.domains.adultverification.adaptor.AdultVerificationAdaptor;
import com.storix.domain.domains.library.adaptor.LibraryAdaptor;
import com.storix.domain.domains.library.domain.LibraryFilter;
import com.storix.domain.domains.library.domain.LibrarySortType;
import com.storix.domain.domains.library.dto.LibraryCounts;
import com.storix.domain.domains.library.dto.LibraryWorksRow;
import com.storix.domain.domains.library.dto.StandardLibraryWorksInfo;
import com.storix.domain.domains.plus.adaptor.ReviewAdaptor;
import com.storix.domain.domains.readingthread.adaptor.ReadingThreadAdaptor;
import com.storix.domain.domains.works.adaptor.WorksAdaptor;
import com.storix.domain.domains.works.domain.AdultContentPolicy;
import com.storix.domain.domains.works.dto.LibraryWorksInfo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.SliceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class LibraryService {

    private final LibraryAdaptor libraryAdaptor;
    private final WorksAdaptor worksAdaptor;
    private final ReviewAdaptor reviewAdaptor;
    private final ReadingThreadAdaptor readingThreadAdaptor;
    private final AdultVerificationAdaptor adultVerificationAdaptor;

    // AI 작품 검색 추천 제외용. 서재 = 지우지 않은 리뷰 또는 읽는 타래가 있는 작품
    @Transactional(readOnly = true)
    public List<Long> findLibraryWorksIds(Long userId) {
        return libraryAdaptor.findAll(userId).stream()
                .map(LibraryWorksRow::worksId)
                .toList();
    }

    @Transactional(readOnly = true)
    public LibraryCounts getCounts(Long userId) {
        return new LibraryCounts(
                libraryAdaptor.countAll(userId),
                (int) reviewAdaptor.countActiveReviewsByUserId(userId),
                (int) readingThreadAdaptor.countByUserId(userId)
        );
    }

    // 메모 수 · 최근 회차는 비워서 돌려준다. UseCase 가 캐시로 채운다
    @Transactional(readOnly = true)
    public Slice<StandardLibraryWorksInfo> getLibraryWorksInfo(Long userId, Long viewerId,
                                                               LibraryFilter filter, LibrarySortType sort, Pageable pageable) {
        Slice<LibraryWorksRow> rows = libraryAdaptor.findPage(userId, filter, sort, pageable);
        if (rows.isEmpty()) {
            return new SliceImpl<>(List.of(), pageable, rows.hasNext());
        }

        List<Long> worksIds = rows.stream().map(LibraryWorksRow::worksId).toList();
        List<LibraryWorksInfo> worksList = worksAdaptor.getLibraryWorksInfo(worksIds);
        Map<Long, LibraryWorksInfo> worksMap = worksList.stream()
                .collect(Collectors.toMap(LibraryWorksInfo::worksId, Function.identity()));
        boolean excludeAdult = excludeAdultFor(viewerId, worksList);

        List<StandardLibraryWorksInfo> content = rows.stream()
                .map(row -> {
                    LibraryWorksInfo works = worksMap.get(row.worksId());
                    if (works == null) {
                        log.atError()
                                .addKeyValue("worksId", row.worksId())
                                .log(">>> [Library] 서재 작품 works 정보 없음");
                        return null;
                    }
                    return StandardLibraryWorksInfo.of(works, row, excludeAdult, userId.equals(viewerId));
                })
                .filter(Objects::nonNull)
                .toList();

        return new SliceImpl<>(content, pageable, rows.hasNext());
    }

    // 서재 내 작품 검색. 메모 수 · 최근 회차는 UseCase 가 채운다
    @Transactional(readOnly = true)
    public Slice<StandardLibraryWorksInfo> searchLibraryWorksInfo(Long userId, String keyword, Pageable pageable) {
        List<LibraryWorksRow> rows = libraryAdaptor.findAll(userId);
        if (rows.isEmpty()) {
            return new SliceImpl<>(List.of(), pageable, false);
        }

        List<Long> allWorksIds = rows.stream().map(LibraryWorksRow::worksId).toList();
        Slice<LibraryWorksInfo> worksSlice = worksAdaptor.searchLibraryWorksInfoByIds(allWorksIds, keyword, pageable);
        Map<Long, LibraryWorksRow> rowMap = rows.stream()
                .collect(Collectors.toMap(LibraryWorksRow::worksId, Function.identity()));
        boolean excludeAdult = excludeAdultFor(userId, worksSlice.getContent());

        List<StandardLibraryWorksInfo> content = worksSlice.getContent().stream()
                .map(works -> StandardLibraryWorksInfo.of(works, rowMap.get(works.worksId()), excludeAdult, true))
                .toList();

        return new SliceImpl<>(content, pageable, worksSlice.hasNext());
    }

    // 성인 작품이 실제로 섞여 있을 때만 인증 여부를 조회한다
    private boolean excludeAdultFor(Long userId, List<LibraryWorksInfo> worksList) {
        return worksList.stream().anyMatch(works -> AdultContentPolicy.isAdultOnly(works.ageClassification()))
                && adultVerificationAdaptor.excludeAdultFor(userId);
    }

}
