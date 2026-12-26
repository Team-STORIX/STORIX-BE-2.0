package com.storix.domain.domains.readingthread.publisher;

import com.storix.domain.domains.readingthread.event.ReadingThreadMemoLikeChangedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ReadingThreadMemoLikePublisher {

    private final ApplicationEventPublisher eventPublisher;

    // 좋아요가 바뀌는 트랜잭션 안에서 부른다. 캐시는 커밋 뒤에 지운다
    public void publishChanged(Long memoId) {
        eventPublisher.publishEvent(new ReadingThreadMemoLikeChangedEvent(memoId));
    }
}
