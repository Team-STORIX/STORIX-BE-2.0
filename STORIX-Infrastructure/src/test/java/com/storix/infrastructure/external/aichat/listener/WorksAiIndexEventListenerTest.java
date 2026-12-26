package com.storix.infrastructure.external.aichat.listener;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.storix.domain.domains.search.event.WorksAiIndexEvent;
import com.storix.domain.domains.search.service.WorksAiDocumentService;
import com.storix.infrastructure.external.aichat.client.AiServerClient;
import com.storix.infrastructure.external.aichat.dto.AiServerIndexRequest;
import feign.Request;
import feign.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.stream.LongStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@DisplayName("[AI 검색] 작품 색인 요청")
class WorksAiIndexEventListenerTest {

    private final AiServerClient client = mock(AiServerClient.class);
    private final WorksAiDocumentService documentService = mock(WorksAiDocumentService.class);

    private WorksAiIndexEventListener listener(boolean enabled) {
        return new WorksAiIndexEventListener(client, documentService, new ObjectMapper(), enabled);
    }

    private static Response response(int status, String body) {
        Request request = Request.create(Request.HttpMethod.POST, "http://storix-ai/internal/index/works",
                Map.of(), null, StandardCharsets.UTF_8, null);
        return Response.builder().status(status).request(request).body(body, StandardCharsets.UTF_8).build();
    }

    @Test
    @DisplayName("꺼져 있으면 부르지 않는다")
    void skipWhenDisabled() {
        listener(false).onEvent(new WorksAiIndexEvent(List.of(1L), List.of(2L)));

        verify(client, never()).indexWorks(any(), any());
    }

    @Test
    @DisplayName("넣기는 100개씩 나누고 지우기는 따로 보낸다")
    void chunkUpsertsAndSendDeletes() {
        given(documentService.findDocuments(anyList())).willReturn(List.of());
        given(client.indexWorks(any(), any())).willAnswer(invocation -> response(200, "{\"indexed\":0,\"deleted\":0,\"failedWorkIds\":[]}"));
        List<Long> upserts = LongStream.rangeClosed(1, 150).boxed().toList();

        listener(true).onEvent(new WorksAiIndexEvent(upserts, List.of(999L)));

        ArgumentCaptor<AiServerIndexRequest> captor = ArgumentCaptor.forClass(AiServerIndexRequest.class);
        verify(client, times(3)).indexWorks(captor.capture(), any());
        verify(documentService).findDocuments(upserts.subList(0, 100));
        verify(documentService).findDocuments(upserts.subList(100, 150));
        assertThat(captor.getAllValues().get(2).deleteWorkIds()).containsExactly(999L);
        assertThat(captor.getAllValues().get(2).upserts()).isEmpty();
    }

    @Test
    @DisplayName("모든 묶음이 200 이면 true, 하나라도 거절되면 false")
    void reportWhetherAllSent() {
        given(documentService.findDocuments(anyList())).willReturn(List.of());
        given(client.indexWorks(any(), any()))
                .willAnswer(invocation -> response(200, "{\"indexed\":0,\"deleted\":0,\"failedWorkIds\":[]}"))
                .willAnswer(invocation -> response(404, "{}"));

        assertThat(listener(true).index(List.of(1L), List.of())).isTrue();
        assertThat(listener(true).index(List.of(1L), List.of())).isFalse();
    }

    @Test
    @DisplayName("503 이면 다시 보낸다")
    void retryOnUnavailable() {
        given(client.indexWorks(any(), any()))
                .willReturn(response(503, "{\"code\":\"SEARCH_UNAVAILABLE\"}"))
                .willReturn(response(200, "{\"indexed\":0,\"deleted\":1,\"failedWorkIds\":[]}"));

        listener(true).onEvent(new WorksAiIndexEvent(List.of(), List.of(5L)));

        verify(client, times(2)).indexWorks(any(), any());
    }

    @Test
    @DisplayName("AI 배포 전 404 · 형식 오류 422 는 다시 보내지 않는다")
    void noRetryOnClientError() {
        given(client.indexWorks(any(), any())).willReturn(response(404, "{}"));

        listener(true).onEvent(new WorksAiIndexEvent(List.of(), List.of(5L)));

        verify(client, times(1)).indexWorks(any(), any());
    }
}
