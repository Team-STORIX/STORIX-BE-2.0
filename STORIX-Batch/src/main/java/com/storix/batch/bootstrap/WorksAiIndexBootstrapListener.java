package com.storix.batch.bootstrap;

import com.storix.domain.domains.search.dto.WorksAiIndexPlan;
import com.storix.domain.domains.search.service.WorksAiIndexSyncService;
import com.storix.domain.domains.search.service.WorksIndexService;
import com.storix.domain.domains.search.service.WorksAiIndexedIdsCacheHelper;
import com.storix.domain.domains.works.service.WorksSyncPolicy;
import com.storix.infrastructure.external.aichat.client.AiServerClient;
import com.storix.infrastructure.external.aichat.dto.AiServerIndexRequest;
import com.storix.infrastructure.external.aichat.listener.WorksAiIndexEventListener;
import feign.Request;
import feign.Response;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class WorksAiIndexBootstrapListener {

    private static final int MAX_ATTEMPTS = 30;
    private static final Duration RETRY_INTERVAL = Duration.ofSeconds(10);
    private static final Request.Options OPTIONS = new Request.Options(2, TimeUnit.SECONDS, 10, TimeUnit.SECONDS, true);
    private static final AiServerIndexRequest EMPTY = new AiServerIndexRequest(List.of(), List.of());

    private final AiServerClient aiServerClient;
    private final WorksAiIndexSyncService worksAiIndexSyncService;
    private final WorksAiIndexedIdsCacheHelper worksAiIndexedIdsCacheHelper;
    private final WorksAiIndexEventListener worksAiIndexEventListener;
    private final WorksIndexService worksIndexService;
    private final WorksSyncPolicy worksSyncPolicy;
    private final boolean enabled;

    public WorksAiIndexBootstrapListener(AiServerClient aiServerClient, WorksAiIndexSyncService worksAiIndexSyncService,
                                         WorksAiIndexedIdsCacheHelper worksAiIndexedIdsCacheHelper,
                                         WorksAiIndexEventListener worksAiIndexEventListener,
                                         WorksIndexService worksIndexService, WorksSyncPolicy worksSyncPolicy,
                                         @Value("${ai.index.enabled}") boolean enabled) {
        this.aiServerClient = aiServerClient;
        this.worksAiIndexSyncService = worksAiIndexSyncService;
        this.worksAiIndexedIdsCacheHelper = worksAiIndexedIdsCacheHelper;
        this.worksAiIndexEventListener = worksAiIndexEventListener;
        this.worksIndexService = worksIndexService;
        this.worksSyncPolicy = worksSyncPolicy;
        this.enabled = enabled;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void syncAfterStartup() {
        if (!enabled || !worksSyncPolicy.reindexOnStartup()) {
            return;
        }
        Thread thread = new Thread(this::syncWhenAiReady, "works-ai-index-bootstrap");
        thread.setDaemon(true);
        thread.start();
    }

    void syncWhenAiReady() {
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            try (Response response = aiServerClient.indexWorks(EMPTY, OPTIONS)) {
                worksIndexService.isAliasMissing();
                if (response.status() == 200) {
                    WorksAiIndexPlan plan = WorksAiIndexPlan.of(
                            worksAiIndexSyncService.findAllWorksIds(), worksAiIndexedIdsCacheHelper.load());
                    boolean allSent = worksAiIndexEventListener.index(plan.upsertWorksIds(), plan.deleteWorksIds());
                    if (allSent) {
                        worksAiIndexedIdsCacheHelper.replace(plan.upsertWorksIds());
                    }
                    log.atInfo()
                            .addKeyValue("upserts", plan.upsertWorksIds().size())
                            .addKeyValue("deletes", plan.deleteWorksIds().size())
                            .addKeyValue("allSent", allSent)
                            .log(">>> [AiIndex] 기동 시 작품 색인 맞춤");
                    return;
                }
            } catch (Exception e) {
                log.atDebug().addKeyValue("attempt", attempt).addKeyValue("cause", e.getMessage())
                        .log(">>> [AiIndex] AI 서버 대기");
            }
            try {
                Thread.sleep(RETRY_INTERVAL.toMillis());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
        log.atWarn().addKeyValue("attempts", MAX_ATTEMPTS).log(">>> [AiIndex] AI 서버가 뜨지 않아 기동 시 색인 건너뜀");
    }
}
