package com.storix.domain.domains.search.publisher;

import com.storix.domain.domains.search.event.WorksAiIndexEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;

@Component
@RequiredArgsConstructor
public class WorksAiIndexPublisher {

    private final ApplicationEventPublisher eventPublisher;

    // 작품 저장이 커밋된 뒤에 부른다. AI 색인은 비동기라 응답을 막지 않는다
    public void publish(Collection<Long> upsertWorksIds, Collection<Long> deleteWorksIds) {
        if (upsertWorksIds.isEmpty() && deleteWorksIds.isEmpty()) {
            return;
        }
        eventPublisher.publishEvent(new WorksAiIndexEvent(
                upsertWorksIds.stream().distinct().toList(),
                deleteWorksIds.stream().distinct().toList()));
    }

    public void upsert(Collection<Long> worksIds) {
        publish(worksIds, List.of());
    }

    public void delete(Collection<Long> worksIds) {
        publish(List.of(), worksIds);
    }
}
