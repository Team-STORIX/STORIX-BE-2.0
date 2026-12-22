package com.storix.api.domain.readingthread.helper;

import com.storix.domain.domains.library.dto.StandardLibraryWorksInfo;
import com.storix.domain.domains.readingthread.dto.ReadingThreadStats;
import com.storix.domain.domains.readingthread.service.ReadingThreadService;
import com.storix.domain.domains.readingthread.service.ReadingThreadStatsCacheHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;

// 타래 메모 수 · 최근 회차를 읽는다. 서재 목록 · 검색에는 캐시에서 한 번에 꺼내고 없는 타래만 DB 에서 한 번에 센다
@Component
@RequiredArgsConstructor
public class ReadingThreadStatsReadHelper {

    private final ReadingThreadService readingThreadService;
    private final ReadingThreadStatsCacheHelper readingThreadStatsCacheHelper;

    // 타래 하나. 캐시에 없으면 DB 에서 세서 넣는다
    public ReadingThreadStats getStats(Long threadId) {
        ReadingThreadStats stats = readingThreadStatsCacheHelper.find(threadId);
        if (stats == null) {
            stats = readingThreadService.getStats(threadId);
            readingThreadStatsCacheHelper.save(threadId, stats);
        }
        return stats;
    }

    public Slice<StandardLibraryWorksInfo> fillStats(Slice<StandardLibraryWorksInfo> works) {
        // 남의 비공개 타래는 메모 수 · 최근 회차를 안 보여주므로 세지 않는다
        List<Long> threadIds = works.getContent().stream()
                .filter(info -> !info.isThreadLocked())
                .map(StandardLibraryWorksInfo::readingThreadId)
                .filter(Objects::nonNull)
                .toList();
        if (threadIds.isEmpty()) {
            return works;
        }

        Map<Long, ReadingThreadStats> stats = readingThreadStatsCacheHelper.findAll(threadIds);
        List<Long> missedIds = threadIds.stream().filter(id -> !stats.containsKey(id)).toList();
        if (!missedIds.isEmpty()) {
            Map<Long, ReadingThreadStats> counted = readingThreadService.getStatsByThreadIds(missedIds);
            readingThreadStatsCacheHelper.saveAll(counted);
            stats.putAll(counted);
        }

        return works.map(info -> info.readingThreadId() == null
                ? info
                : info.withThreadStats(stats.get(info.readingThreadId())));
    }
}
