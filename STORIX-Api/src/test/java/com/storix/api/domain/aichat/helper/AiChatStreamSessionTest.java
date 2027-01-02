package com.storix.api.domain.aichat.helper;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.storix.api.domain.aichat.controller.dto.AiChatDoneDebug;
import com.storix.api.domain.aichat.controller.dto.AiChatDoneEvent;
import com.storix.api.domain.aichat.controller.dto.AiChatErrorDebug;
import com.storix.api.domain.aichat.controller.dto.AiChatErrorEvent;
import com.storix.api.domain.aichat.controller.dto.AiChatMatchedClue;
import com.storix.api.domain.aichat.controller.dto.AiChatQuestion;
import com.storix.api.domain.aichat.controller.dto.AiChatRawWork;
import com.storix.api.domain.aichat.controller.dto.AiChatRecommendedWork;
import com.storix.api.domain.aichat.controller.dto.AiChatUsage;
import com.storix.api.domain.aichat.controller.dto.AiChatWorksDebug;
import com.storix.api.domain.aichat.controller.dto.AiChatWorksEvent;
import com.storix.domain.domains.aichat.domain.AiChatAnswerStatus;
import com.storix.domain.domains.aichat.dto.AiChatAnswerInfo;
import com.storix.domain.domains.aichat.service.AiChatMessageService;
import com.storix.domain.domains.works.domain.Genre;
import com.storix.domain.domains.works.domain.Platform;
import com.storix.domain.domains.works.domain.WorksType;
import com.storix.domain.domains.works.dto.WorksCardInfo;
import com.storix.domain.domains.works.service.WorksCardService;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyEmitter;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("[AI 채팅] 답변 스트림 저장")
class AiChatStreamSessionTest {

    private static final AiChatAnswerInfo ANSWER = new AiChatAnswerInfo(200L, LocalDateTime.of(2027, 1, 2, 21, 30));
    private static final AiChatQuestion QUESTION =
            new AiChatQuestion(1L, 10L, 100L, "로판 추천", false, false, Set.of(), null, false, true);

    private static final AiChatDoneDebug DONE_DEBUG =
            new AiChatDoneDebug(5123L, List.of(new AiChatUsage("claude-sonnet-5-5", 10, 5, 3, 7)));

    private static final AiChatWorksDebug DEBUG = new AiChatWorksDebug(List.of(1L, 2L), List.of(999L, 1L));

    @Mock
    private SseEmitter emitter;
    @Mock
    private AiChatMessageService aiChatMessageService;
    @Mock
    private WorksCardService worksCardService;
    @Mock
    private AiChatUsageLimitHelper aiChatUsageLimitHelper;

    private AiChatStreamSession session;
    private final SimpleMeterRegistry meterRegistry = new SimpleMeterRegistry();

    @BeforeEach
    void setUp() {
        session = new AiChatStreamSession(QUESTION, emitter, aiChatMessageService, worksCardService,
                new AiChatWorksJsonHelper(new ObjectMapper()), new AiChatMetricsHelper(meterRegistry, "mock"), aiChatUsageLimitHelper);
    }

    private static WorksCardInfo card(long id) {
        return new WorksCardInfo(id, "작품 " + id, "작가", null, WorksType.WEBTOON, Genre.ROFAN, List.of(Platform.KAKAO_PAGE), false);
    }

    private static AiChatRawWork raw(int rank, long id) {
        return new AiChatRawWork(rank, id, "이유", List.of(new AiChatMatchedClue("로판", "GENRE")));
    }

    @Test
    @DisplayName("글자를 모아 답변으로 저장하고, DB 에 없는 작품은 빼고 저장한다")
    void saveAnswerWithKnownWorks() throws IOException {
        given(worksCardService.findCards(any())).willReturn(Map.of(1L, card(1L)));
        given(aiChatMessageService.saveAnswer(eq(10L), anyString(), any(), any(), any())).willReturn(ANSWER);

        session.token("조건에 가까운 ");
        session.token("작품이에요.");
        session.works(List.of(raw(1, 1L), raw(2, 999L)), "mock", DEBUG);
        session.done(AiChatAnswerStatus.OK, DONE_DEBUG);

        ArgumentCaptor<String> worksJson = ArgumentCaptor.forClass(String.class);
        verify(aiChatMessageService).saveAnswer(eq(10L), eq("조건에 가까운 작품이에요."), eq(AiChatAnswerStatus.OK),
                worksJson.capture(), eq("mock"));
        assertThat(worksJson.getValue()).contains("\"workId\":1").doesNotContain("999");
        assertThat(session.isFinished()).isTrue();
        verify(emitter).complete();
    }

    @Test
    @DisplayName("성인 인증 전이어도 19금 작품은 버리지 않고 저장한다. 표지는 보여 줄 때 가린다")
    void keepAdultWorksWhenNotVerified() {
        WorksCardInfo adult = new WorksCardInfo(5L, "19금", "작가", "cover.png", WorksType.WEBTOON, Genre.ROFAN, List.of(Platform.KAKAO_PAGE), true);
        given(worksCardService.findCards(any())).willReturn(Map.of(5L, adult));
        given(aiChatMessageService.saveAnswer(eq(10L), anyString(), any(), any(), any())).willReturn(ANSWER);

        session.token("찾았어요");
        session.works(List.of(raw(1, 5L)), "v1", DEBUG);
        session.done(AiChatAnswerStatus.OK, DONE_DEBUG);

        ArgumentCaptor<String> worksJson = ArgumentCaptor.forClass(String.class);
        verify(aiChatMessageService).saveAnswer(eq(10L), eq("찾았어요"), eq(AiChatAnswerStatus.OK), worksJson.capture(), eq("v1"));
        assertThat(worksJson.getValue()).contains("\"workId\":5");
    }

    @Test
    @DisplayName("앱 연결이 끊겨도 답변은 끝까지 저장한다")
    void saveEvenWhenDisconnected() throws IOException {
        willThrow(new IOException("끊김")).given(emitter).send(any(SseEmitter.SseEventBuilder.class));
        given(aiChatMessageService.saveAnswer(eq(10L), anyString(), any(), isNull(), isNull())).willReturn(ANSWER);

        session.token("답변");
        session.done(AiChatAnswerStatus.NO_RESULT, DONE_DEBUG);

        verify(aiChatMessageService).saveAnswer(10L, "답변", AiChatAnswerStatus.NO_RESULT, null, null);
        verify(emitter, never()).complete();
    }

    @Test
    @DisplayName("첫 글자 시간과 답변 결과를 지표로 남긴다")
    void recordMetrics() {
        given(worksCardService.findCards(any())).willReturn(Map.of(1L, card(1L)));
        given(aiChatMessageService.saveAnswer(eq(10L), anyString(), any(), any(), any())).willReturn(ANSWER);

        session.token("첫 ");
        session.token("글자");
        session.works(List.of(raw(1, 1L)), "v1", DEBUG);
        session.done(AiChatAnswerStatus.OK, DONE_DEBUG);

        assertThat(meterRegistry.get("ai.chat.first.token").tag("responder", "mock").timer().count()).isEqualTo(1);
        assertThat(meterRegistry.get("ai.chat.answer").tags("status", "OK", "error", "none").timer().count()).isEqualTo(1);
    }

    @Test
    @DisplayName("done 으로 저장된 답변만 사용 횟수에 센다")
    void recordUsageOnlyWhenDone() {
        given(aiChatMessageService.saveAnswer(eq(10L), anyString(), any(), any(), any())).willReturn(ANSWER);

        session.done(AiChatAnswerStatus.NO_RESULT, DONE_DEBUG);

        verify(aiChatUsageLimitHelper).record(1L);
    }

    @Test
    @DisplayName("오류는 ERROR 와 오류 코드로 지표에 남기고 사용 횟수에는 넣지 않는다")
    void recordErrorMetrics() {
        session.error("TIMEOUT", "잠시 후 다시 시도해 주세요.");

        verify(aiChatUsageLimitHelper, never()).record(any());

        assertThat(meterRegistry.get("ai.chat.answer").tags("status", "ERROR", "error", "TIMEOUT").timer().count()).isEqualTo(1);
        assertThat(meterRegistry.find("ai.chat.first.token").timer()).isNull();
    }

    @Test
    @DisplayName("오류는 ERROR 답변으로 남긴다")
    void errorIsSaved() {
        session.error("TIMEOUT", "잠시 후 다시 시도해 주세요.");

        verify(aiChatMessageService).saveAnswer(10L, "잠시 후 다시 시도해 주세요.", AiChatAnswerStatus.ERROR, null, null);
        assertThat(session.isFinished()).isTrue();
    }

    @Test
    @DisplayName("답변 저장이 실패해도 스트림은 닫는다")
    void closeWhenSaveFails() throws IOException {
        given(aiChatMessageService.saveAnswer(eq(10L), anyString(), any(), any(), any()))
                .willThrow(new IllegalStateException("DB"));

        session.done(AiChatAnswerStatus.OK, DONE_DEBUG);

        assertThat(session.isFinished()).isTrue();
        verify(emitter).complete();
    }

    private AiChatWorksEvent sentWorksEvent() throws IOException {
        return sentEvent(AiChatWorksEvent.class);
    }

    private <T> T sentEvent(Class<T> type) throws IOException {
        ArgumentCaptor<SseEmitter.SseEventBuilder> sent = ArgumentCaptor.forClass(SseEmitter.SseEventBuilder.class);
        verify(emitter, atLeastOnce()).send(sent.capture());
        return sent.getAllValues().stream()
                .flatMap(builder -> builder.build().stream())
                .map(ResponseBodyEmitter.DataWithMediaType::getData)
                .filter(type::isInstance)
                .map(type::cast)
                .findFirst()
                .orElseThrow();
    }

    @Test
    @DisplayName("debug 대상이 아니면 works 이벤트에 debug 칸이 없다")
    void noDebugForOthers() throws IOException {
        given(worksCardService.findCards(any())).willReturn(Map.of(1L, card(1L)));

        session.works(List.of(raw(1, 1L)), "v1", DEBUG);

        AiChatWorksEvent event = sentWorksEvent();
        assertThat(event.debug()).isNull();
        assertThat(new ObjectMapper().findAndRegisterModules().writeValueAsString(event)).doesNotContain("debug");
    }

    @Test
    @DisplayName("debug 대상이 아니면 error 이벤트에 debug 칸이 없다")
    void noErrorDebugForOthers() throws IOException {
        session.error("SEARCH_UNAVAILABLE", "잠시 후 다시 시도해 주세요.", new AiChatErrorDebug(DONE_DEBUG.usage()));

        AiChatErrorEvent event = sentEvent(AiChatErrorEvent.class);
        assertThat(event.debug()).isNull();
        assertThat(new ObjectMapper().findAndRegisterModules().writeValueAsString(event)).doesNotContain("debug");
    }

    @Test
    @DisplayName("debug 대상이면 error 이벤트에 오류 전까지 쓴 사용량을, AI 서버에 닿기 전 실패면 빈 목록을 보낸다")
    void errorDebugForTester() throws IOException {
        AiChatStreamSession debugSession = debugSession();
        debugSession.error("SEARCH_UNAVAILABLE", "잠시 후 다시 시도해 주세요.", new AiChatErrorDebug(DONE_DEBUG.usage()));

        assertThat(new ObjectMapper().writeValueAsString(sentEvent(AiChatErrorEvent.class))).contains(
                "\"code\":\"SEARCH_UNAVAILABLE\"",
                "\"debug\":{\"usage\":[{\"model\":\"claude-sonnet-5-5\",\"inputTokens\":10,"
                        + "\"outputTokens\":5,\"cacheReadTokens\":3,\"cacheWriteTokens\":7}]}");

        AiChatStreamSession beforeServer = debugSession();
        beforeServer.error("INTERNAL", "잠시 후 다시 시도해 주세요.");
        ArgumentCaptor<SseEmitter.SseEventBuilder> sent = ArgumentCaptor.forClass(SseEmitter.SseEventBuilder.class);
        verify(emitter, atLeastOnce()).send(sent.capture());
        AiChatErrorEvent last = sent.getAllValues().stream()
                .flatMap(builder -> builder.build().stream())
                .map(ResponseBodyEmitter.DataWithMediaType::getData)
                .filter(AiChatErrorEvent.class::isInstance)
                .map(AiChatErrorEvent.class::cast)
                .reduce((first, second) -> second)
                .orElseThrow();
        assertThat(last.debug().usage()).isEmpty();
    }

    @Test
    @DisplayName("debug 대상이면 답변 저장 실패 error 에도 done 의 사용량을 보낸다")
    void saveFailedErrorKeepsUsage() throws IOException {
        given(aiChatMessageService.saveAnswer(eq(10L), anyString(), any(), any(), any()))
                .willThrow(new IllegalStateException("DB"));

        debugSession().done(AiChatAnswerStatus.OK, DONE_DEBUG);

        AiChatErrorEvent event = sentEvent(AiChatErrorEvent.class);
        assertThat(event.code()).isEqualTo("INTERNAL");
        assertThat(event.debug().usage()).isEqualTo(DONE_DEBUG.usage());
    }

    private AiChatStreamSession debugSession() {
        AiChatQuestion debugQuestion = new AiChatQuestion(1L, 10L, 100L, "로판 추천", false, false, Set.of(), null, true, true);
        return new AiChatStreamSession(debugQuestion, emitter, aiChatMessageService,
                worksCardService, new AiChatWorksJsonHelper(new ObjectMapper()),
                new AiChatMetricsHelper(meterRegistry, "mock"), aiChatUsageLimitHelper);
    }

    @Test
    @DisplayName("debug 대상이 아니면 done 이벤트에 debug 칸이 없다")
    void noDoneDebugForOthers() throws IOException {
        given(aiChatMessageService.saveAnswer(eq(10L), anyString(), any(), any(), any())).willReturn(ANSWER);

        session.done(AiChatAnswerStatus.OK, DONE_DEBUG);

        AiChatDoneEvent event = sentEvent(AiChatDoneEvent.class);
        assertThat(event.debug()).isNull();
        assertThat(new ObjectMapper().findAndRegisterModules().writeValueAsString(event)).doesNotContain("debug");
    }

    @Test
    @DisplayName("debug 대상이면 거르기 전 ID 를 그대로 보내고, 저장하는 작품 목록에는 넣지 않는다")
    void debugForTester() throws IOException {
        AiChatQuestion debugQuestion = new AiChatQuestion(1L, 10L, 100L, "로판 추천", false, false, Set.of(), null, true, true);
        AiChatStreamSession debugSession = new AiChatStreamSession(debugQuestion, emitter, aiChatMessageService,
                worksCardService, new AiChatWorksJsonHelper(new ObjectMapper()),
                new AiChatMetricsHelper(meterRegistry, "mock"), aiChatUsageLimitHelper);
        given(worksCardService.findCards(any())).willReturn(Map.of(1L, card(1L)));
        given(aiChatMessageService.saveAnswer(eq(10L), anyString(), any(), any(), any())).willReturn(ANSWER);

        debugSession.works(List.of(raw(1, 1L)), "v1", DEBUG);
        debugSession.done(AiChatAnswerStatus.OK, DONE_DEBUG);

        AiChatWorksEvent event = sentWorksEvent();
        assertThat(event.recommendedWorks()).extracting(AiChatRecommendedWork::workId).containsExactly(1L);
        assertThat(event.debug().candidateWorkIds()).containsExactly(1L, 2L);
        assertThat(event.debug().rawRecommendedWorkIds()).containsExactly(999L, 1L);

        ArgumentCaptor<String> worksJson = ArgumentCaptor.forClass(String.class);
        verify(aiChatMessageService).saveAnswer(eq(10L), anyString(), any(), worksJson.capture(), eq("v1"));
        assertThat(worksJson.getValue()).doesNotContain("candidateWorkIds").doesNotContain("999");

        AiChatDoneEvent done = sentEvent(AiChatDoneEvent.class);
        assertThat(done.messageId()).isEqualTo(200L);
        assertThat(done.createdAt()).isEqualTo(ANSWER.createdAt());
        assertThat(new ObjectMapper().findAndRegisterModules().writeValueAsString(done)).contains(
                "\"debug\":{\"elapsedMs\":5123,\"usage\":[{\"model\":\"claude-sonnet-5-5\",\"inputTokens\":10,"
                        + "\"outputTokens\":5,\"cacheReadTokens\":3,\"cacheWriteTokens\":7}]}");
    }
}
