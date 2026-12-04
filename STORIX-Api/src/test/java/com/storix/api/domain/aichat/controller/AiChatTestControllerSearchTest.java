package com.storix.api.domain.aichat.controller;

import com.storix.api.domain.aichat.helper.AiChatTesterSearchHelper;
import com.storix.api.domain.aichat.usecase.AiChatTestUseCase;
import com.storix.domain.domains.aichat.service.AiChatResetService;
import com.storix.domain.domains.user.adaptor.AuthUserDetails;
import com.storix.domain.domains.user.domain.Role;
import com.storix.domain.domains.works.domain.WorksType;
import com.storix.infrastructure.external.aichat.client.AiServerClient;
import com.storix.infrastructure.external.aichat.dto.AiServerChatTurn;
import com.storix.infrastructure.external.aichat.dto.AiServerSearchRequest;
import feign.Request;
import feign.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("[AI 채팅] 테스터 AI 검색 원본 스트림")
class AiChatTestControllerSearchTest {

    private static final Long ME = 7L;
    private static final String BODY = """
            {
              "question": "회귀 로판 추천",
              "policy": {"adultDefault": true, "adultVerified": true, "workTypes": ["WEBNOVEL"], "excludedWorkIds": [11, 12]},
              "context": {
                "turns": [{"role": "user", "text": "로판", "workIds": []}, {"role": "assistant", "text": "이건 어때요", "workIds": [3]}],
                "shownWorkIds": [3],
                "conditions": ["회귀"]
              },
              "chatId": 999, "userId": 99
            }""";
    private static final String AI_SSE = """
            event: progress
            data: {"event":"progress","step":"search","message":"작품 찾는 중"}

            : heartbeat

            event: works
            data: {"event":"works","recommendedWorks":[{"rank":1,"workId":999}],"candidateWorkIds":[3,999]}

            event: done
            data: {"event":"done","status":"OK","usage":[{"model":"claude-sonnet-5-5","inputTokens":10,"outputTokens":5,"cacheReadTokens":0,"cacheWriteTokens":7}],"elapsedMs":1200}

            """;

    private final AiServerClient aiServerClient = mock(AiServerClient.class);
    private final AiChatResetService aiChatResetService = mock(AiChatResetService.class);
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        AiChatTesterSearchHelper helper = new AiChatTesterSearchHelper(aiServerClient, Runnable::run);
        AiChatTestController controller = new AiChatTestController(new AiChatTestUseCase(aiChatResetService, helper));
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
                .build();
        AuthUserDetails me = new AuthUserDetails(ME, Role.TESTER);
        SecurityContextHolder.getContext()
                .setAuthentication(new UsernamePasswordAuthenticationToken(me, null, me.getAuthorities()));
    }

    @AfterEach
    void clear() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("policy · context 는 받은 그대로, userId 는 로그인 본인으로 AI 에 넘기고 SSE 를 가공 없이 돌려준다")
    void passThrough() throws Exception {
        given(aiServerClient.searchStream(any())).willReturn(response(200, "text/event-stream", AI_SSE));

        MvcResult started = mockMvc.perform(post("/api/v1/ai/chat/tester/search/stream")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(BODY))
                .andExpect(request().asyncStarted())
                .andReturn();
        MvcResult result = mockMvc.perform(asyncDispatch(started))
                .andExpect(status().isOk())
                .andReturn();

        assertThat(result.getResponse().getContentType()).startsWith(MediaType.TEXT_EVENT_STREAM_VALUE);
        assertThat(result.getResponse().getContentAsString(StandardCharsets.UTF_8)).isEqualTo(AI_SSE);

        ArgumentCaptor<AiServerSearchRequest> sent = ArgumentCaptor.forClass(AiServerSearchRequest.class);
        verify(aiServerClient).searchStream(sent.capture());
        AiServerSearchRequest request = sent.getValue();
        assertThat(request.userId()).isEqualTo(ME);
        assertThat(request.chatId()).isZero();
        assertThat(request.messageId()).isPositive();
        assertThat(request.question()).isEqualTo("회귀 로판 추천");
        assertThat(request.policy().adultDefault()).isTrue();
        assertThat(request.policy().adultVerified()).isTrue();
        assertThat(request.policy().workTypes()).isEqualTo(Set.of(WorksType.WEBNOVEL));
        assertThat(request.policy().excludedWorkIds()).containsExactly(11L, 12L);
        assertThat(request.context().turns()).containsExactly(
                new AiServerChatTurn("user", "로판", List.of()),
                new AiServerChatTurn("assistant", "이건 어때요", List.of(3L)));
        assertThat(request.context().shownWorkIds()).containsExactly(3L);
        assertThat(request.context().conditions()).containsExactly("회귀");
        verifyNoInteractions(aiChatResetService);
    }

    @Test
    @DisplayName("AI 가 2xx 가 아니면 상태 코드와 본문을 그대로 돌려준다")
    void passAiError() throws Exception {
        given(aiServerClient.searchStream(any()))
                .willReturn(response(422, "application/json", "{\"detail\":\"question too long\"}"));

        mockMvc.perform(post("/api/v1/ai/chat/tester/search/stream")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(BODY))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(content().string("{\"detail\":\"question too long\"}"));
    }

    @Test
    @DisplayName("question · policy · context 가 없으면 AI 를 부르지 않는다")
    void rejectMissingFields() throws Exception {
        mockMvc.perform(post("/api/v1/ai/chat/tester/search/stream")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"question\": \"로판\"}"))
                .andExpect(status().isBadRequest());

        verify(aiServerClient, never()).searchStream(any());
    }

    private static Response response(int status, String contentType, String body) {
        Map<String, Collection<String>> headers = Map.of("Content-Type", List.of(contentType));
        return Response.builder()
                .status(status)
                .reason("")
                .headers(headers)
                .request(Request.create(Request.HttpMethod.POST, "/internal/search/stream", Map.of(), null,
                        StandardCharsets.UTF_8, null))
                .body(body, StandardCharsets.UTF_8)
                .build();
    }
}
