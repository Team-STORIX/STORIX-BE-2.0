package com.storix.infrastructure.external.aichat.listener;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.storix.domain.domains.works.dto.WorksAiDocument;
import com.storix.domain.domains.search.event.WorksAiIndexEvent;
import com.storix.domain.domains.search.service.WorksAiDocumentService;
import com.storix.infrastructure.external.aichat.client.AiServerClient;
import com.storix.infrastructure.external.aichat.dto.AiServerIndexRequest;
import com.storix.infrastructure.external.aichat.dto.AiServerIndexResponse;
import feign.Request;
import feign.Response;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.io.InputStream;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class WorksAiIndexEventListener {

    private static final int UPSERT_CHUNK_SIZE = 100;
    private static final int MAX_ATTEMPTS = 3;
    private static final long BACKOFF_MS = 1_000;
    private static final Request.Options OPTIONS = new Request.Options(2, TimeUnit.SECONDS, 10, TimeUnit.SECONDS, true);

    private final AiServerClient aiServerClient;
    private final WorksAiDocumentService worksAiDocumentService;
    private final ObjectMapper objectMapper;
    private final boolean enabled;

    public WorksAiIndexEventListener(AiServerClient aiServerClient, WorksAiDocumentService worksAiDocumentService,
                                     ObjectMapper objectMapper, @Value("${ai.index.enabled}") boolean enabled) {
        this.aiServerClient = aiServerClient;
        this.worksAiDocumentService = worksAiDocumentService;
        this.objectMapper = objectMapper;
        this.enabled = enabled;
    }

    // 실패해도 작품 저장은 그대로. 다음 AI 전체 색인 때 맞춰진다
    @Async("aiIndexExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onEvent(WorksAiIndexEvent event) {
        if (!enabled) {
            return;
        }
        index(event.upsertWorksIds(), event.deleteWorksIds());
    }

    public boolean index(List<Long> upserts, List<Long> deletes) {
        boolean allSent = true;
        // 1. 넣기 · 고치기. 문서를 DB 에서 읽어야 해서 작게 나눈다
        for (int from = 0; from < upserts.size(); from += UPSERT_CHUNK_SIZE) {
            List<Long> chunk = upserts.subList(from, Math.min(from + UPSERT_CHUNK_SIZE, upserts.size()));
            List<WorksAiDocument> documents = worksAiDocumentService.findDocuments(chunk);
            allSent &= send(new AiServerIndexRequest(documents, List.of()), chunk);
        }

        // 2. 지우기
        for (int from = 0; from < deletes.size(); from += AiServerIndexRequest.MAX_SIZE) {
            List<Long> chunk = deletes.subList(from, Math.min(from + AiServerIndexRequest.MAX_SIZE, deletes.size()));
            allSent &= send(new AiServerIndexRequest(List.of(), chunk), chunk);
        }
        return allSent;
    }

    // 503 · 연결 실패 · 타임아웃만 다시 보낸다. 같은 요청을 다시 보내도 결과가 같다
    private boolean send(AiServerIndexRequest request, List<Long> worksIds) {
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            try (Response response = aiServerClient.indexWorks(request, OPTIONS)) {
                if (response.status() == 200) {
                    AiServerIndexResponse result;
                    try (InputStream body = response.body().asInputStream()) {
                        result = objectMapper.readValue(body, AiServerIndexResponse.class);
                    }
                    if (!result.failedWorkIds().isEmpty()) {
                        log.atWarn()
                                .addKeyValue("failedWorkIds", result.failedWorkIds())
                                .log(">>> [AiIndex] 작품 일부 색인 실패");
                    }
                    return true;
                }
                if (response.status() != 503) {
                    log.atWarn()
                            .addKeyValue("status", response.status())
                            .addKeyValue("worksIds", worksIds)
                            .log(">>> [AiIndex] 작품 색인 거절");
                    return false;
                }
            } catch (Exception e) {
                log.atWarn()
                        .addKeyValue("attempt", attempt)
                        .addKeyValue("cause", e.getMessage())
                        .log(">>> [AiIndex] 작품 색인 요청 실패");
            }
            if (attempt < MAX_ATTEMPTS) {
                try {
                    Thread.sleep(BACKOFF_MS * attempt);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
        log.atWarn()
                .addKeyValue("worksIds", worksIds)
                .log(">>> [AiIndex] 작품 색인 재시도 끝에 실패");
        return false;
    }
}
