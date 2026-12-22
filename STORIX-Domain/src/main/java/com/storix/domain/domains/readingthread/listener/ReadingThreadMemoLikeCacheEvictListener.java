package com.storix.domain.domains.readingthread.listener;

import com.storix.domain.domains.readingthread.event.ReadingThreadMemoLikeChangedEvent;
import com.storix.domain.domains.readingthread.service.ReadingThreadMemoLikeCacheHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class ReadingThreadMemoLikeCacheEvictListener {

    private final ReadingThreadMemoLikeCacheHelper readingThreadMemoLikeCacheHelper;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void on(ReadingThreadMemoLikeChangedEvent event) {
        readingThreadMemoLikeCacheHelper.evict(event.memoId());
    }
}
