package com.storix.batch.bootstrap;

import com.storix.domain.domains.search.service.WorksAiIndexSyncService;
import com.storix.domain.domains.search.service.WorksIndexService;
import com.storix.domain.domains.search.service.WorksAiIndexedIdsCacheHelper;
import com.storix.domain.domains.works.service.WorksSyncPolicy;
import com.storix.infrastructure.external.aichat.client.AiServerClient;
import com.storix.infrastructure.external.aichat.listener.WorksAiIndexEventListener;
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
    private final WorksAiIndexEventListener sender = mock(WorksAiIndexEventListener.class);
    private final WorksIndexService worksIndexService = mock(WorksIndexService.class);

    private WorksAiIndexBootstrapListener listener(String profile, boolean enabled) {
        return new WorksAiIndexBootstrapListener(client, syncService, cacheHelper, sender, worksIndexService,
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
        given(sender.index(List.of(1L, 2L), List.of(9L))).willReturn(true);

        listener("dev", true).syncWhenAiReady();

        verify(sender).index(List.of(1L, 2L), List.of(9L));
        verify(cacheHelper).replace(List.of(1L, 2L));
    }

    @Test
    @DisplayName("보내다 실패한 묶음이 있으면 지난 목록을 그대로 두어 다음 기동에 다시 지운다")
    void keepPreviousIdsWhenSendFails() {
        given(client.indexWorks(any(), any())).willReturn(response(200));
        given(syncService.findAllWorksIds()).willReturn(List.of(1L));
        given(cacheHelper.load()).willReturn(Set.of(9L));
        given(sender.index(List.of(1L), List.of(9L))).willReturn(false);

        listener("dev", true).syncWhenAiReady();

        verify(cacheHelper, never()).replace(any());
    }

    @Test
    @DisplayName("prod 는 동기화로 작품이 바뀌지 않아 하지 않는다")
    void skipOnProd() {
        listener("prod", true).syncAfterStartup();

        verify(client, after(200).never()).indexWorks(any(), any());
        verifyNoInteractions(syncService, cacheHelper, sender);
    }

    @Test
    @DisplayName("AI 색인이 꺼져 있으면 하지 않는다")
    void skipWhenDisabled() {
        listener("dev", false).syncAfterStartup();

        verify(client, after(200).never()).indexWorks(any(), any());
        verifyNoInteractions(syncService, cacheHelper, sender);
    }
}
