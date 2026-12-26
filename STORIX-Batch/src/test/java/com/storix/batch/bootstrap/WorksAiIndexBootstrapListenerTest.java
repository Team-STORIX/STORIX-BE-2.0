package com.storix.batch.bootstrap;

import com.storix.domain.domains.search.publisher.WorksAiIndexPublisher;
import com.storix.domain.domains.search.service.WorksAiIndexSyncService;
import com.storix.domain.domains.search.service.WorksAiIndexedIdsCacheHelper;
import com.storix.domain.domains.works.service.WorksSyncPolicy;
import com.storix.infrastructure.external.aichat.client.AiServerClient;
import feign.Request;
import feign.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.after;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@DisplayName("[AI 검색] 기동 시 AI 색인 맞춤")
class WorksAiIndexBootstrapListenerTest {

    private final AiServerClient client = mock(AiServerClient.class);
    private final WorksAiIndexSyncService syncService = mock(WorksAiIndexSyncService.class);
    private final WorksAiIndexedIdsCacheHelper cacheHelper = mock(WorksAiIndexedIdsCacheHelper.class);
    private final WorksAiIndexPublisher publisher = mock(WorksAiIndexPublisher.class);

    private WorksAiIndexBootstrapListener listener(String profile, boolean enabled) {
        return new WorksAiIndexBootstrapListener(client, syncService, cacheHelper, publisher,
                new WorksSyncPolicy(profile), enabled);
    }

    private static Response response(int status) {
        Request request = Request.create(Request.HttpMethod.POST, "http://storix-ai/internal/index/works",
                Map.of(), null, StandardCharsets.UTF_8, null);
        return Response.builder().status(status).request(request).body("{}", StandardCharsets.UTF_8).build();
    }

    @Test
    @DisplayName("AI 서버가 받으면 DB 작품은 넣고 사라진 작품은 지운 뒤 목록을 저장한다")
    void syncWhenReady() {
        given(client.indexWorks(any(), any())).willReturn(response(200));
        given(syncService.findAllWorksIds()).willReturn(List.of(1L, 2L));
        given(cacheHelper.load()).willReturn(Set.of(2L, 9L));

        listener("dev", true).syncWhenAiReady();

        verify(publisher).publish(List.of(1L, 2L), List.of(9L));
        verify(cacheHelper).replace(List.of(1L, 2L));
    }

    @Test
    @DisplayName("prod 는 동기화로 작품이 바뀌지 않아 하지 않는다")
    void skipOnProd() {
        listener("prod", true).syncAfterStartup();

        verify(client, after(200).never()).indexWorks(any(), any());
        verifyNoInteractions(syncService, cacheHelper, publisher);
    }

    @Test
    @DisplayName("AI 색인이 꺼져 있으면 하지 않는다")
    void skipWhenDisabled() {
        listener("dev", false).syncAfterStartup();

        verify(client, after(200).never()).indexWorks(any(), any());
        verifyNoInteractions(syncService, cacheHelper, publisher);
    }
}
