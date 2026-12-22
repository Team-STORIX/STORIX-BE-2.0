package com.storix.domain.domains.library.listener;

import com.storix.domain.domains.library.event.LibraryCountChangedEvent;
import com.storix.domain.domains.library.service.LibraryCountCacheHelper;
import com.storix.domain.domains.readingthread.event.ReadingThreadStatsChangedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class LibraryCountCacheEvictListener {

    private final LibraryCountCacheHelper libraryCountCacheHelper;

    // 커밋 전에 지우면 그사이 조회가 옛 값을 다시 캐싱한다
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void on(LibraryCountChangedEvent event) {
        libraryCountCacheHelper.evictCounts(event.userId());
    }

    // 첫 메모 · 마지막 메모 삭제로 타래가 생기거나 없어지면 서재 작품 수가 바뀐다
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void on(ReadingThreadStatsChangedEvent event) {
        libraryCountCacheHelper.evictCounts(event.userId());
    }
}
