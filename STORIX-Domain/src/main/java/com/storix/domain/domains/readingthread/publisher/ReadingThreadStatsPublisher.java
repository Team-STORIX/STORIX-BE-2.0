package com.storix.domain.domains.readingthread.publisher;

import com.storix.domain.domains.readingthread.event.ReadingThreadStatsChangedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ReadingThreadStatsPublisher {

    private final ApplicationEventPublisher eventPublisher;

    // 메모가 바뀌는 트랜잭션 안에서 부른다. 타래 통계와 그 유저 서재 개수 캐시를 커밋 뒤에 지운다
    public void publishChanged(Long threadId, Long userId) {
        eventPublisher.publishEvent(new ReadingThreadStatsChangedEvent(threadId, userId));
    }
}
