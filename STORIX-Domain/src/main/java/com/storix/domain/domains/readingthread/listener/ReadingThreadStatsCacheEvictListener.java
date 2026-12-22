package com.storix.domain.domains.readingthread.listener;

import com.storix.domain.domains.readingthread.event.ReadingThreadStatsChangedEvent;
import com.storix.domain.domains.readingthread.service.ReadingThreadStatsCacheHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class ReadingThreadStatsCacheEvictListener {

    private final ReadingThreadStatsCacheHelper readingThreadStatsCacheHelper;

    // 커밋 전에 지우면 그사이 조회가 옛 값을 다시 캐싱한다
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void on(ReadingThreadStatsChangedEvent event) {
        readingThreadStatsCacheHelper.evict(event.threadId());
    }
}
